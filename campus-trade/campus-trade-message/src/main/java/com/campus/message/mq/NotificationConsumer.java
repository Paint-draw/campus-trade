package com.campus.message.mq;

import com.campus.message.entity.Notification;
import com.campus.message.feign.UserNotifyFeignClient;
import com.campus.message.service.NotificationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;

import static com.campus.common.constant.CommonConstants.NOTIFICATION_QUEUE;

@Slf4j
@Component
public class NotificationConsumer {

    private final NotificationService notificationService;
    private final UserNotifyFeignClient notifyFeignClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public NotificationConsumer(NotificationService notificationService,
            UserNotifyFeignClient notifyFeignClient) {
        this.notificationService = notificationService;
        this.notifyFeignClient = notifyFeignClient;
    }

    @RabbitListener(queues = NOTIFICATION_QUEUE)
    public void onNotification(Message amqpMsg, Channel channel) throws IOException {
        long deliveryTag = amqpMsg.getMessageProperties().getDeliveryTag();
        try {
            byte[] body = amqpMsg.getBody();
            @SuppressWarnings("unchecked")
            Map<String, Object> data = objectMapper.readValue(body, Map.class);

            Long userId = Long.valueOf(data.get("userId").toString());
            String type = (String) data.get("type");
            String title = (String) data.get("title");
            String content = (String) data.get("content");
            Long relatedId = data.get("relatedId") != null ?
                    Long.valueOf(data.get("relatedId").toString()) : null;

            Notification notification = new Notification();
            notification.setUserId(userId);
            notification.setType(type);
            notification.setTitle(title);
            notification.setContent(content);
            notification.setRelatedId(relatedId);

            // MQ 消息中的 skipPush 标记：true=发送者已确认接收者关闭了通知
            boolean skipPush = Boolean.TRUE.equals(data.get("skipPush"));
            if (skipPush) {
                notificationService.save(notification);
            } else {
                // 未标记 skipPush 时，Feign 二次确认（兜底 Goods 服务发来的消息）
                if (isTypeEnabled(userId, type)) {
                    notificationService.createAndPush(notification);
                } else {
                    notificationService.save(notification);
                }
            }

            channel.basicAck(deliveryTag, false);
        } catch (Exception e) {
            log.error("消费通知消息失败: {}", new String(amqpMsg.getBody()), e);
            channel.basicAck(deliveryTag, false);
        }
    }

    private boolean isTypeEnabled(Long userId, String type) {
        try {
            var result = notifyFeignClient.getSetting(userId);
            if (result == null || !result.isSuccess() || result.getData() == null) return true;
            String settingKey = typeMap(type);
            Object val = result.getData().get(settingKey);
            return val == null || !Integer.valueOf(0).equals(val);
        } catch (Exception e) {
            return true; // Feign 失败默认推送
        }
    }

    private String typeMap(String type) {
        return switch (type) {
            case "FOLLOW" -> "followNotify";
            case "COMMENT", "COMMENT_REPLY" -> "commentNotify";
            case "COMMENT_LIKE" -> "commentLikeNotify";
            case "ORDER" -> "orderNotify";
            default -> "systemNotify";
        };
    }
}
