package com.campus.message.mq;

import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;

import static com.campus.common.constant.CommonConstants.*;

/**
 * 消费订单服务产生的消息，生成系统通知
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventConsumer {

    private final com.campus.message.service.MessageService messageService;

    @RabbitListener(queues = ORDER_CREATE_QUEUE)
    public void onOrderCreate(Map<String, Object> data, Message amqpMsg, Channel channel) throws IOException {
        try {
            Long buyerId = Long.valueOf(data.get("buyerId").toString());
            Long sellerId = Long.valueOf(data.get("sellerId").toString());
            String goodsTitle = (String) data.get("goodsTitle");
            String orderNo = (String) data.get("orderNo");

            // 通知卖家：有新订单创建
            com.campus.message.dto.SendMessageDTO dto = new com.campus.message.dto.SendMessageDTO();
            dto.setReceiverId(sellerId);
            dto.setContent("您的商品【" + goodsTitle + "】已有新订单，订单号：" + orderNo);
            dto.setType("SYSTEM");
            // 使用系统ID 0L 发送系统消息
            messageService.sendMessage(0L, dto);

            channel.basicAck(amqpMsg.getMessageProperties().getDeliveryTag(), false);
            log.info("消费订单创建事件成功: orderNo={}", orderNo);
        } catch (Exception e) {
            log.error("消费订单创建事件失败", e);
            channel.basicNack(amqpMsg.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    @RabbitListener(queues = ORDER_PAY_QUEUE)
    public void onOrderPay(Map<String, Object> data, Message amqpMsg, Channel channel) throws IOException {
        try {
            Long buyerId = Long.valueOf(data.get("buyerId").toString());
            Long sellerId = Long.valueOf(data.get("sellerId").toString());
            String goodsTitle = (String) data.get("goodsTitle");
            String orderNo = (String) data.get("orderNo");

            // 通知卖家：有新订单付款
            com.campus.message.dto.SendMessageDTO dto = new com.campus.message.dto.SendMessageDTO();
            dto.setReceiverId(sellerId);
            dto.setContent("您的商品【" + goodsTitle + "】已有买家付款，订单号：" + orderNo);
            dto.setType("SYSTEM");
            // 使用系统ID 0L 发送系统消息
            messageService.sendMessage(0L, dto);

            channel.basicAck(amqpMsg.getMessageProperties().getDeliveryTag(), false);
            log.info("消费订单支付事件成功: orderNo={}", orderNo);
        } catch (Exception e) {
            log.error("消费订单支付事件失败", e);
            channel.basicNack(amqpMsg.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    @RabbitListener(queues = ORDER_CANCEL_QUEUE)
    public void onOrderCancel(Map<String, Object> data, Message amqpMsg, Channel channel) throws IOException {
        try {
            Long buyerId = Long.valueOf(data.get("buyerId").toString());
            String goodsTitle = (String) data.get("goodsTitle");
            String orderNo = (String) data.get("orderNo");

            com.campus.message.dto.SendMessageDTO dto = new com.campus.message.dto.SendMessageDTO();
            dto.setReceiverId(buyerId);
            dto.setContent("您的订单【" + orderNo + "】（" + goodsTitle + "）已取消");
            dto.setType("SYSTEM");
            messageService.sendMessage(0L, dto);

            channel.basicAck(amqpMsg.getMessageProperties().getDeliveryTag(), false);
        } catch (Exception e) {
            log.error("消费订单取消事件失败", e);
            channel.basicNack(amqpMsg.getMessageProperties().getDeliveryTag(), false, false);
        }
    }
}
