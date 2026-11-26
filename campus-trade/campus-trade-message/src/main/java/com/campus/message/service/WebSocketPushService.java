package com.campus.message.service;

import com.campus.common.constant.CommonConstants;
import com.campus.message.entity.Notification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * WebSocket 推送服务
 * 将消息和通知实时推送到目标用户
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WebSocketPushService {

    private final SimpMessagingTemplate messagingTemplate;
    private final RedisTemplate<String, Object> redisTemplate;

    /** 推送聊天消息到目标用户 */
    public void pushChatMessage(Long receiverId, Map<String, Object> chatMsg) {
        try {
            messagingTemplate.convertAndSendToUser(
                    String.valueOf(receiverId), "/chat", chatMsg);
            log.debug("WebSocket 推送聊天消息: receiverId={}", receiverId);
        } catch (Exception e) {
            log.error("WebSocket 推送聊天消息失败: receiverId={}", receiverId, e);
        }
    }

    /** 推送通知到目标用户 */
    public void pushNotification(Long userId, Notification notification) {
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("id", notification.getId());
            data.put("type", notification.getType());
            data.put("title", notification.getTitle());
            data.put("content", notification.getContent());
            data.put("relatedId", notification.getRelatedId());
            data.put("isRead", notification.getIsRead());
            data.put("createTime", notification.getCreateTime());

            messagingTemplate.convertAndSendToUser(
                    String.valueOf(userId), "/notification", data);
            log.debug("WebSocket 推送通知: userId={}, type={}", userId, notification.getType());
        } catch (Exception e) {
            log.error("WebSocket 推送通知失败: userId={}", userId, e);
        }
    }

    /** 判断用户是否在线 */
    public boolean isUserOnline(Long userId) {
        return Boolean.TRUE.equals(
                redisTemplate.opsForSet().isMember(CommonConstants.WS_ONLINE_USERS, userId.toString()));
    }

    /** 推送未读消息数（用于红点提醒） */
    public void pushUnreadCount(Long userId, int chatUnread, int notifyUnread) {
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("chatUnread", chatUnread);
            data.put("notifyUnread", notifyUnread);
            data.put("totalUnread", chatUnread + notifyUnread);
            messagingTemplate.convertAndSendToUser(
                    String.valueOf(userId), "/unread", data);
        } catch (Exception e) {
            log.error("推送未读数失败: userId={}", userId, e);
        }
    }
}
