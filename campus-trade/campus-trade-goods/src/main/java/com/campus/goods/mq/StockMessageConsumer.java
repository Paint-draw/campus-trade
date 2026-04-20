package com.campus.goods.mq;

import com.campus.common.constant.CommonConstants;
import com.campus.goods.dto.StockDeductMessage;
import com.campus.goods.service.GoodsStockService;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class StockMessageConsumer {

    private final GoodsStockService goodsStockService;

    /**
     * 监听库存扣减队列
     */
    @RabbitListener(queues = CommonConstants.STOCK_DEDUCT_QUEUE)
    public void handleStockDeduct(StockDeductMessage message, Channel channel, Message mqMessage) throws IOException {
        try {
            log.info("收到库存扣减消息: goodsId={}, orderId={}, type={}", 
                    message.getGoodsId(), message.getOrderId(), message.getType());

            Long result;
            if ("deduct".equals(message.getType())) {
                // 扣减库存
                result = goodsStockService.deductStock(
                        message.getGoodsId(),
                        message.getOrderId(),
                        message.getUserId(),
                        message.getQuantity()
                );

                if (result == -1) {
                    log.error("库存扣减失败，库存不足: goodsId={}, orderId={}", 
                            message.getGoodsId(), message.getOrderId());
                    // 库存不足，拒绝消息，不重试
                    channel.basicNack(mqMessage.getMessageProperties().getDeliveryTag(), false, false);
                    return;
                } else if (result == -2) {
                    log.warn("重复扣减，忽略: goodsId={}, orderId={}", 
                            message.getGoodsId(), message.getOrderId());
                } else {
                    log.info("库存扣减成功: goodsId={}, orderId={}, 剩余库存={}", 
                            message.getGoodsId(), message.getOrderId(), result);
                }
            } else if ("rollback".equals(message.getType())) {
                // 回滚库存
                result = goodsStockService.rollbackStock(
                        message.getGoodsId(),
                        message.getOrderId(),
                        message.getQuantity()
                );

                if (result == -1) {
                    log.warn("没有扣减记录，无需回滚: goodsId={}, orderId={}", 
                            message.getGoodsId(), message.getOrderId());
                } else {
                    log.info("库存回滚成功: goodsId={}, orderId={}, 恢复后库存={}", 
                            message.getGoodsId(), message.getOrderId(), result);
                }
            }

            // 手动确认消息
            channel.basicAck(mqMessage.getMessageProperties().getDeliveryTag(), false);

            // 同步库存到数据库（确保数据库库存与Redis一致）
            goodsStockService.syncStockToDb(message.getGoodsId());

        } catch (Exception e) {
            log.error("处理库存扣减消息异常: goodsId={}, orderId={}", 
                    message.getGoodsId(), message.getOrderId(), e);
            // 重试
            channel.basicNack(mqMessage.getMessageProperties().getDeliveryTag(), false, true);
        }
    }
}
