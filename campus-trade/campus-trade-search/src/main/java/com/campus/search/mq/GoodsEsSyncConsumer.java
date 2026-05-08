package com.campus.search.mq;

import cn.hutool.json.JSONUtil;
import com.campus.search.entity.GoodsDoc;
import com.campus.search.service.GoodsSearchService;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 商品 ES 同步消费者
 * 监听商品服务发送的 MQ 消息，异步同步商品数据到 Elasticsearch
 */
@Slf4j
@Component
public class GoodsEsSyncConsumer {

    @Resource
    private GoodsSearchService goodsSearchService;

    // 兼容 ISO 格式: 2026-04-27T20:11:19 或 2026-05-07T00:38:54.915677900
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    /**
     * 监听商品 ES 同步队列
     * 直接接收字节数组，手动反序列化为本地 GoodsSyncMessage 类型
     */
    @RabbitListener(queues = GoodsEsSyncMQConfig.GOODS_ES_QUEUE)
    public void handleGoodsSync(Message message, Channel channel) throws IOException {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        GoodsSyncMessage syncMessage = null;
        
        try {
            // 从消息体中获取JSON字符串
            String jsonBody = new String(message.getBody(), StandardCharsets.UTF_8);
            log.info("收到商品 ES 同步消息: {}", jsonBody);
            
            // 手动反序列化为本地 GoodsSyncMessage 类型
            syncMessage = JSONUtil.toBean(jsonBody, GoodsSyncMessage.class);

            log.info("解析消息成功: goodsId={}, type={}", 
                    syncMessage.getGoodsId(), syncMessage.getType());

            // 处理消息
            processGoodsMessage(syncMessage);

            // 手动确认消息
            channel.basicAck(deliveryTag, false);
            log.info("商品 ES 同步消息处理成功: goodsId={}, type={}", 
                    syncMessage.getGoodsId(), syncMessage.getType());
            
        } catch (Exception e) {
            if (syncMessage != null) {
                log.error("处理商品 ES 同步消息失败: goodsId={}, type={}", 
                        syncMessage.getGoodsId(), syncMessage.getType(), e);
            } else {
                log.error("处理商品 ES 同步消息失败（反序列化前）", e);
            }
            
            // 判断是否重新入队
            Boolean redelivered = message.getMessageProperties().getRedelivered();
            if (Boolean.TRUE.equals(redelivered)) {
                // 已经重试过，拒绝消息并进入死信队列
                log.error("消息重试失败，进入死信队列: goodsId={}", 
                        syncMessage != null ? syncMessage.getGoodsId() : "unknown");
                channel.basicNack(deliveryTag, false, false);
            } else {
                // 重新入队重试
                log.warn("消息处理失败，重新入队: goodsId={}", 
                        syncMessage != null ? syncMessage.getGoodsId() : "unknown");
                channel.basicNack(deliveryTag, false, true);
            }
        }
    }

    /**
     * 处理商品消息
     */
    private void processGoodsMessage(GoodsSyncMessage message) {
        String type = message.getType();
        Long goodsId = message.getGoodsId();
        
        switch (type.toUpperCase()) {
            case "INSERT":
                // 新增商品到 ES
                GoodsDoc insertDoc = convertToGoodsDoc(message);
                goodsSearchService.addGoods(insertDoc);
                log.info("商品新增到 ES 成功: goodsId={}", goodsId);
                break;
                
            case "UPDATE":
                // 更新 ES 中的商品
                GoodsDoc updateDoc = convertToGoodsDoc(message);
                goodsSearchService.updateGoods(updateDoc);
                log.info("商品更新到 ES 成功: goodsId={}", goodsId);
                break;
                
            case "DELETE":
                // 从 ES 删除商品
                goodsSearchService.deleteGoods(goodsId);
                log.info("商品从 ES 删除成功: goodsId={}", goodsId);
                break;
                
            default:
                log.warn("未知的操作类型: {}", type);
                break;
        }
    }

    /**
     * 将消息转换为 GoodsDoc
     */
    private GoodsDoc convertToGoodsDoc(GoodsSyncMessage message) {
        GoodsDoc doc = new GoodsDoc();
        
        doc.setId(message.getGoodsId());
        doc.setUserId(message.getUserId());
        doc.setCategoryId(message.getCategoryId());
        doc.setTitle(message.getTitle());
        doc.setDescription(message.getDescription());
        doc.setPrice(message.getPrice());
        doc.setImages(message.getImages());
        doc.setCondition(message.getCondition());
        doc.setStatus(message.getStatus());
        doc.setViewCount(message.getViewCount());
        doc.setLocation(message.getLocation());
        doc.setStock(message.getStock());
        
        if (message.getCreateTime() != null) {
            doc.setCreateTime(LocalDateTime.parse(message.getCreateTime(), FORMATTER));
        }
        
        return doc;
    }
}
