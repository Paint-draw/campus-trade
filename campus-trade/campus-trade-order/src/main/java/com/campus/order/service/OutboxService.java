package com.campus.order.service;

import cn.hutool.core.lang.UUID;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.common.constant.CommonConstants;
import com.campus.order.entity.Order;
import com.campus.order.entity.OutboxMessage;
import com.campus.order.feign.GoodsFeignClient;
import com.campus.order.mapper.OutboxMessageMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 本地消息表服务
 * 1. 订单操作时写入消息（与业务同事务）
 * 2. 定时扫描→消费（创建订单/发MQ通知）→标记完成
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OutboxService extends ServiceImpl<OutboxMessageMapper, OutboxMessage> {

    private final RabbitTemplate rabbitTemplate;
    private final GoodsFeignClient goodsFeignClient;
    private final com.campus.order.mapper.OrderMapper orderMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /** 写入待处理消息 */
    public void savePending(String orderNo, String messageType, Map<String, Object> payload) {
        OutboxMessage msg = new OutboxMessage();
        msg.setOrderNo(orderNo);
        msg.setMessageType(messageType);
        try { msg.setPayload(objectMapper.writeValueAsString(payload)); }
        catch (Exception e) { msg.setPayload(payload.toString()); }
        msg.setStatus(0);
        msg.setRetryCount(0);
        msg.setNextRetryTime(LocalDateTime.now().plusSeconds(2));
        save(msg);
    }

    /**
     * 定时任务: 扫描并处理待处理消息
     * SECKILL_ORDER → 创建MySQL订单
     * ORDER_NOTIFY → 发送MQ通知
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public int processPending() {
        List<OutboxMessage> pending = list(new LambdaQueryWrapper<OutboxMessage>()
                .eq(OutboxMessage::getStatus, 0)
                .le(OutboxMessage::getNextRetryTime, LocalDateTime.now())
                .lt(OutboxMessage::getRetryCount, 5)
                .orderByAsc(OutboxMessage::getCreateTime)
                .last("LIMIT 50"));

        int count = 0;
        for (OutboxMessage msg : pending) {
            try {
                if ("SECKILL_ORDER".equals(msg.getMessageType())) {
                    processSeckillOrder(msg);
                    count++;
                } else if ("ORDER_NOTIFY".equals(msg.getMessageType())) {
                    // 发送原始JSON字节 + Content-Type，消费者自动反序列化为Map
                    byte[] raw = msg.getPayload().getBytes(java.nio.charset.StandardCharsets.UTF_8);
                    org.springframework.amqp.core.MessageProperties props = new org.springframework.amqp.core.MessageProperties();
                    props.setContentType("application/json");
                    rabbitTemplate.send(CommonConstants.ORDER_EXCHANGE,
                            CommonConstants.ORDER_CREATE_KEY,
                            new org.springframework.amqp.core.Message(raw, props));
                    count++;
                }
                msg.setStatus(1);
                updateById(msg);
            } catch (Exception e) {
                log.error("处理outbox失败: id={}, type={}", msg.getId(), msg.getMessageType(), e);
                msg.setRetryCount(msg.getRetryCount() + 1);
                msg.setNextRetryTime(LocalDateTime.now().plusSeconds(
                        (long) Math.min(Math.pow(2, msg.getRetryCount()) * 10, 300)));
                updateById(msg);
            }
        }
        return count;
    }

    /** 从outbox消息创建真实的MySQL订单 */
    @SuppressWarnings("unchecked")
    private void processSeckillOrder(OutboxMessage msg) throws Exception {
        Map<String, Object> data = objectMapper.readValue(msg.getPayload(), Map.class);
        Long userId = Long.valueOf(data.get("userId").toString());
        Long goodsId = Long.valueOf(data.get("goodsId").toString());

        // 查商品信息（同步Feign，保证订单数据完整）
        var goodsResult = goodsFeignClient.getGoodsDetail(goodsId);
        if (!goodsResult.isSuccess() || goodsResult.getData() == null) {
            throw new RuntimeException("商品不存在");
        }
        Map<String, Object> goods = goodsResult.getData();
        Long sellerId = Long.valueOf(goods.get("userId").toString());

        Order order = new Order();
        order.setOrderNo("SK" + UUID.fastUUID().toString(true));
        order.setBuyerId(userId);
        order.setSellerId(sellerId);
        order.setGoodsId(goodsId);
        order.setGoodsTitle((String) goods.get("title"));
        Object imgList = goods.get("imageList");
        if (imgList instanceof List && !((List<?>) imgList).isEmpty()) {
            order.setGoodsImage(((List<?>) imgList).get(0).toString());
        }
        order.setAmount(new BigDecimal(goods.get("price").toString()));
        order.setStatus(0); // 待确认
        orderMapper.insert(order);

        // 同步库存到MySQL
        try { goodsFeignClient.syncStock(goodsId); } catch (Exception e) { log.error("同步库存失败", e); }

        // 库存归零则自动下架商品
        Object remaining = data.get("remaining");
        if (remaining != null && Integer.parseInt(remaining.toString()) <= 0) {
            try {
                goodsFeignClient.offShelf(goodsId);
                log.info("[Outbox] 库存归零，自动下架: goodsId={}", goodsId);
            } catch (Exception e) {
                log.error("[Outbox] 自动下架失败: goodsId={}", goodsId, e);
            }
        }

        // 发通知MQ
        Map<String, Object> notifyPayload = new HashMap<>();
        notifyPayload.put("buyerId", userId);
        notifyPayload.put("sellerId", sellerId);
        notifyPayload.put("goodsTitle", order.getGoodsTitle());
        notifyPayload.put("orderNo", order.getOrderNo());
        savePending(order.getOrderNo(), "ORDER_NOTIFY", notifyPayload);

        log.info("[Outbox] 订单创建: orderNo={}", order.getOrderNo());
    }
}
