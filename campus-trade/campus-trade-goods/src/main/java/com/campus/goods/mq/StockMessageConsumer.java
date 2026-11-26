package com.campus.goods.mq;

import cn.hutool.json.JSONUtil;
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
import java.nio.charset.StandardCharsets;

/**
 * 库存同步消费者：把 Redis 当前库存回写 MySQL。
 * 读 Redis 再写库，重复消费结果一致。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StockMessageConsumer {

    private final GoodsStockService goodsStockService;

    @RabbitListener(queues = CommonConstants.STOCK_DEDUCT_QUEUE)
    public void onStockSync(Message message, Channel channel) throws IOException {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        try {
            String json = new String(message.getBody(), StandardCharsets.UTF_8);
            StockDeductMessage msg = JSONUtil.toBean(json, StockDeductMessage.class);
            if (msg.getGoodsId() == null) {
                throw new IllegalArgumentException("库存同步消息缺少 goodsId");
            }
            boolean synced = goodsStockService.syncStockToDb(msg.getGoodsId());
            channel.basicAck(deliveryTag, false);
            if (synced) {
                log.debug("[库存同步] goodsId={}, orderId={}, 已回写 MySQL", msg.getGoodsId(), msg.getOrderId());
            } else {
                log.debug("[库存同步] 忽略已删除商品: goodsId={}, orderId={}", msg.getGoodsId(), msg.getOrderId());
            }
        } catch (Exception e) {
            log.error("[库存同步] 消费失败: {}", new String(message.getBody(), StandardCharsets.UTF_8), e);
            if (Boolean.TRUE.equals(message.getMessageProperties().getRedelivered())) {
                channel.basicNack(deliveryTag, false, false);
            } else {
                channel.basicNack(deliveryTag, false, true);
            }
        }
    }
}
