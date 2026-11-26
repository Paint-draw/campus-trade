package com.campus.message.config;

import com.campus.common.constant.CommonConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.security.Principal;

/**
 * WebSocket 连接/断开事件监听
 * 维护 Redis 在线用户列表
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketEventListener {

    private final RedisTemplate<String, Object> redisTemplate;

    @EventListener
    public void handleConnect(SessionConnectedEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        Principal principal = accessor.getUser();
        if (principal != null) {
            Long userId = Long.valueOf(principal.getName());
            String sessionId = accessor.getSessionId();
            redisTemplate.opsForSet().add(CommonConstants.WS_ONLINE_USERS, userId.toString());
            // 存储sessionId → userId映射，断开时使用
            redisTemplate.opsForValue().set("ws:session:" + sessionId, userId.toString());
            log.debug("WebSocket 连接建立: userId={}, sessionId={}", userId, sessionId);
        }
    }

    @EventListener
    public void handleDisconnect(SessionDisconnectEvent event) {
        String sessionId = event.getSessionId();
        Object cached = redisTemplate.opsForValue().get("ws:session:" + sessionId);
        if (cached != null) {
            Long userId = Long.valueOf(cached.toString());
            redisTemplate.opsForSet().remove(CommonConstants.WS_ONLINE_USERS, userId.toString());
            redisTemplate.delete("ws:session:" + sessionId);
            log.debug("WebSocket 连接断开: userId={}, sessionId={}", userId, sessionId);
        }
    }
}
