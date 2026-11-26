package com.campus.order.mq;

import com.campus.common.constant.CommonConstants;
import com.campus.order.entity.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderMessageProducer {

    private final RabbitTemplate rabbitTemplate;

    public void sendOrderCreate(Order order) {
        Map<String, Object> msg = buildMsg(order);
        rabbitTemplate.convertAndSend(CommonConstants.ORDER_EXCHANGE, CommonConstants.ORDER_CREATE_KEY, msg);
        log.debug("发送订单创建消息: orderNo={}", order.getOrderNo());
    }

    public void sendOrderPay(Order order) {
        Map<String, Object> msg = buildMsg(order);
        rabbitTemplate.convertAndSend(CommonConstants.ORDER_EXCHANGE, CommonConstants.ORDER_PAY_KEY, msg);
        log.debug("发送订单支付消息: orderNo={}", order.getOrderNo());
    }

    public void sendOrderCancel(Order order) {
        Map<String, Object> msg = buildMsg(order);
        rabbitTemplate.convertAndSend(CommonConstants.ORDER_EXCHANGE, CommonConstants.ORDER_CANCEL_KEY, msg);
        log.debug("发送订单取消消息: orderNo={}", order.getOrderNo());
    }

    private Map<String, Object> buildMsg(Order order) {
        Map<String, Object> msg = new HashMap<>();
        msg.put("orderId", order.getId());
        msg.put("orderNo", order.getOrderNo());
        msg.put("buyerId", order.getBuyerId());
        msg.put("sellerId", order.getSellerId());
        msg.put("goodsId", order.getGoodsId());
        msg.put("goodsTitle", order.getGoodsTitle());
        msg.put("amount", order.getAmount());
        msg.put("status", order.getStatus());
        return msg;
    }
}
