package com.campus.goods.mq;

import com.campus.common.constant.CommonConstants;
import com.campus.goods.dto.StockDeductMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class StockMessageProducer {

    private final RabbitTemplate rabbitTemplate;

    /**
     * 发送库存扣减消息
     */
    public void sendDeductMessage(StockDeductMessage message) {
        try {
            rabbitTemplate.convertAndSend(
                    CommonConstants.STOCK_EXCHANGE,
                    CommonConstants.STOCK_DEDUCT_KEY,
                    message
            );
            log.debug("发送库存扣减消息: goodsId={}, orderId={}", message.getGoodsId(), message.getOrderId());
        } catch (Exception e) {
            log.error("发送库存扣减消息失败: goodsId={}, orderId={}", message.getGoodsId(), message.getOrderId(), e);
            throw new RuntimeException("发送库存扣减消息失败", e);
        }
    }

    /**
     * 发送库存回滚消息
     */
    public void sendRollbackMessage(StockDeductMessage message) {
        try {
            rabbitTemplate.convertAndSend(
                    CommonConstants.STOCK_EXCHANGE,
                    CommonConstants.STOCK_DEDUCT_KEY,
                    message
            );
            log.debug("发送库存回滚消息: goodsId={}, orderId={}", message.getGoodsId(), message.getOrderId());
        } catch (Exception e) {
            log.error("发送库存回滚消息失败: goodsId={}, orderId={}", message.getGoodsId(), message.getOrderId(), e);
            throw new RuntimeException("发送库存回滚消息失败", e);
        }
    }
}
