package com.campus.order.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.common.constant.CommonConstants;
import com.campus.order.entity.OutboxMessage;
import com.campus.order.mapper.OutboxMessageMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 本地消息表服务：
 * 1. 订单事务内写入待发消息
 * 2. 定时扫描并通过 RabbitMQ 投递，失败按指数退避重试
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OutboxService extends ServiceImpl<OutboxMessageMapper, OutboxMessage> {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /** 与订单同事务写入待发消息 */
    public void savePending(String orderNo, String messageType, Map<String, Object> payload) {
        OutboxMessage msg = new OutboxMessage();
        msg.setOrderNo(orderNo);
        msg.setMessageType(messageType);
        try {
            msg.setPayload(objectMapper.writeValueAsString(payload));
        } catch (Exception e) {
            msg.setPayload(payload.toString());
        }
        msg.setStatus(0);
        msg.setRetryCount(0);
        msg.setNextRetryTime(LocalDateTime.now());
        save(msg);
    }

    /**
     * 扫描待发消息：
     * STOCK_SYNC -> 库存服务回写 MySQL
     * ORDER_NOTIFY -> 消息服务生成通知
     */
    public int processPending() {
        List<OutboxMessage> pending = list(new LambdaQueryWrapper<OutboxMessage>()
                .eq(OutboxMessage::getStatus, 0)
                .le(OutboxMessage::getNextRetryTime, LocalDateTime.now())
                .lt(OutboxMessage::getRetryCount, OutboxRetryPolicy.MAX_RETRY)
                .orderByAsc(OutboxMessage::getCreateTime)
                .last("LIMIT 50"));

        int count = 0;
        for (OutboxMessage msg : pending) {
            try {
                if ("STOCK_SYNC".equals(msg.getMessageType())) {
                    sendRaw(CommonConstants.STOCK_EXCHANGE, CommonConstants.STOCK_DEDUCT_KEY, msg.getPayload());
                } else if ("ORDER_NOTIFY".equals(msg.getMessageType())) {
                    sendRaw(CommonConstants.ORDER_EXCHANGE, CommonConstants.ORDER_CREATE_KEY, msg.getPayload());
                } else {
                    log.error("[Outbox] 未知消息类型，标记失败: id={}, type={}", msg.getId(), msg.getMessageType());
                    msg.setStatus(2);
                    updateById(msg);
                    continue;
                }
                msg.setStatus(1);
                updateById(msg);
                count++;
            } catch (Exception e) {
                int retryCount = (msg.getRetryCount() == null ? 0 : msg.getRetryCount()) + 1;
                msg.setRetryCount(retryCount);
                if (OutboxRetryPolicy.isFinalFailure(retryCount)) {
                    msg.setStatus(2);
                    log.error("[Outbox] 重试次数耗尽，标记失败: id={}, type={}", msg.getId(), msg.getMessageType(), e);
                } else {
                    long backoff = OutboxRetryPolicy.backoffSeconds(retryCount);
                    msg.setNextRetryTime(LocalDateTime.now().plusSeconds(backoff));
                    log.warn("[Outbox] 投递失败，{}秒后重试: id={}, retry={}, type={}",
                            backoff, msg.getId(), retryCount, msg.getMessageType(), e);
                }
                updateById(msg);
            }
        }
        return count;
    }

    private void sendRaw(String exchange, String routingKey, String payload) {
        MessageProperties props = new MessageProperties();
        props.setContentType(MessageProperties.CONTENT_TYPE_JSON);
        rabbitTemplate.send(exchange, routingKey,
                new org.springframework.amqp.core.Message(payload.getBytes(StandardCharsets.UTF_8), props));
    }
}
