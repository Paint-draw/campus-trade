package com.campus.goods.mq;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * 商品 ES 同步消息生产者
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GoodsEsSyncProducer {

    private final RabbitTemplate rabbitTemplate;

    /**
     * 发送商品同步消息
     */
    public void sendSyncMessage(GoodsSyncMessage message) {
        try {
            rabbitTemplate.convertAndSend(
                    GoodsEsSyncMQConfig.GOODS_ES_EXCHANGE,
                    GoodsEsSyncMQConfig.GOODS_ES_ROUTING_KEY,
                    message
            );
            log.info("[商品ES同步] 发送同步消息成功: goodsId={}, type={}", 
                    message.getGoodsId(), message.getType());
        } catch (Exception e) {
            log.error("[商品ES同步] 发送同步消息失败: goodsId={}, type={}", 
                    message.getGoodsId(), message.getType(), e);
            // 不抛出异常，避免影响主业务流程
        }
    }

    /**
     * 发送商品新增消息
     */
    public void sendInsertMessage(GoodsSyncMessage message) {
        log.info("[商品ES同步] 准备发送新增消息: goodsId={}", message.getGoodsId());
        sendSyncMessage(message);
    }

    /**
     * 发送商品更新消息
     */
    public void sendUpdateMessage(GoodsSyncMessage message) {
        log.info("[商品ES同步] 准备发送更新消息: goodsId={}", message.getGoodsId());
        sendSyncMessage(message);
    }

    /**
     * 发送商品删除消息
     */
    public void sendDeleteMessage(Long goodsId) {
        log.info("[商品ES同步] 准备发送删除消息: goodsId={}", goodsId);
        GoodsSyncMessage message = GoodsSyncMessage.createDelete(goodsId);
        sendSyncMessage(message);
    }
}
