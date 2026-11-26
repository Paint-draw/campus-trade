package com.campus.message.mq;

import com.campus.common.constant.CommonConstants;
import com.campus.message.entity.Message;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class MessageMqProducer {

    private final RabbitTemplate rabbitTemplate;

    public void sendChatMessage(Message message) {
        Map<String, Object> msg = new HashMap<>();
        msg.put("messageId", message.getId());
        msg.put("senderId", message.getSenderId());
        msg.put("receiverId", message.getReceiverId());
        msg.put("content", message.getContent());
        msg.put("type", message.getType());
        msg.put("sessionId", message.getSessionId());
        msg.put("createTime", message.getCreateTime() != null ? message.getCreateTime().toString() : null);
        rabbitTemplate.convertAndSend(CommonConstants.MESSAGE_EXCHANGE, CommonConstants.CHAT_MESSAGE_KEY, msg);
        log.debug("发送聊天消息到MQ: sessionId={}", message.getSessionId());
    }
}
