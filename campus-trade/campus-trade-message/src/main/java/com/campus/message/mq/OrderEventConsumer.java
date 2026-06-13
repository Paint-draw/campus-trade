package com.campus.message.mq;

import com.campus.message.entity.Notification;
import com.campus.message.feign.UserNotifyFeignClient;
import com.campus.message.service.NotificationService;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;

import static com.campus.common.constant.CommonConstants.*;

@Slf4j
@Component
public class OrderEventConsumer {

    private final NotificationService notificationService;
    private final UserNotifyFeignClient notifyFeignClient;

    public OrderEventConsumer(NotificationService notificationService,
            UserNotifyFeignClient notifyFeignClient) {
        this.notificationService = notificationService;
        this.notifyFeignClient = notifyFeignClient;
    }

    @RabbitListener(queues = ORDER_CREATE_QUEUE)
    public void onOrderCreate(Map<String, Object> data, Message amqpMsg, Channel channel) throws IOException {
        long deliveryTag = amqpMsg.getMessageProperties().getDeliveryTag();
        try {
            Long sellerId = Long.valueOf(data.get("sellerId").toString());
            String goodsTitle = (String) data.get("goodsTitle");
            String orderNo = (String) data.get("orderNo");

            Notification n = new Notification();
            n.setUserId(sellerId);
            n.setType("ORDER");
            n.setTitle("新订单");
            n.setContent("您的商品【" + goodsTitle + "】有新订单: " + orderNo);
            n.setRelatedId(sellerId);
            saveOrPush(n);

            channel.basicAck(deliveryTag, false);
        } catch (Exception e) {
            log.error("消费订单创建事件失败: {}", data, e);
            handleError(amqpMsg, channel, deliveryTag, e);
        }
    }

    @RabbitListener(queues = ORDER_PAY_QUEUE)
    public void onOrderPay(Map<String, Object> data, Message amqpMsg, Channel channel) throws IOException {
        long deliveryTag = amqpMsg.getMessageProperties().getDeliveryTag();
        try {
            Long sellerId = Long.valueOf(data.get("sellerId").toString());
            String goodsTitle = (String) data.get("goodsTitle");
            String orderNo = (String) data.get("orderNo");

            Notification n = new Notification();
            n.setUserId(sellerId);
            n.setType("ORDER");
            n.setTitle("买家已付款");
            n.setContent("您的商品【" + goodsTitle + "】买家已付款: " + orderNo);
            n.setRelatedId(sellerId);
            saveOrPush(n);

            channel.basicAck(deliveryTag, false);
        } catch (Exception e) {
            log.error("消费订单支付事件失败: {}", data, e);
            handleError(amqpMsg, channel, deliveryTag, e);
        }
    }

    @RabbitListener(queues = ORDER_CANCEL_QUEUE)
    public void onOrderCancel(Map<String, Object> data, Message amqpMsg, Channel channel) throws IOException {
        long deliveryTag = amqpMsg.getMessageProperties().getDeliveryTag();
        try {
            Long buyerId = Long.valueOf(data.get("buyerId").toString());
            String goodsTitle = (String) data.get("goodsTitle");
            String orderNo = (String) data.get("orderNo");

            Notification n = new Notification();
            n.setUserId(buyerId);
            n.setType("ORDER");
            n.setTitle("订单已取消");
            n.setContent("您的订单【" + orderNo + "】(" + goodsTitle + ") 已取消");
            n.setRelatedId(buyerId);
            saveOrPush(n);

            channel.basicAck(deliveryTag, false);
        } catch (Exception e) {
            log.error("消费订单取消事件失败: {}", data, e);
            handleError(amqpMsg, channel, deliveryTag, e);
        }
    }

    private void saveOrPush(Notification n) {
        if (isTypeEnabled(n.getUserId(), "ORDER")) {
            notificationService.createAndPush(n);
        } else {
            notificationService.save(n);
        }
    }

    private boolean isTypeEnabled(Long userId, String type) {
        try {
            var result = notifyFeignClient.getSetting(userId);
            if (result == null || !result.isSuccess() || result.getData() == null) return true;
            Object val = result.getData().get("orderNotify");
            return val == null || !Integer.valueOf(0).equals(val);
        } catch (Exception e) {
            return true;
        }
    }

    private void handleError(Message amqpMsg, Channel channel, long deliveryTag, Exception e) throws IOException {
        if (Boolean.TRUE.equals(amqpMsg.getMessageProperties().getRedelivered())) {
            channel.basicNack(deliveryTag, false, false);
        } else {
            channel.basicNack(deliveryTag, false, true);
        }
    }
}
