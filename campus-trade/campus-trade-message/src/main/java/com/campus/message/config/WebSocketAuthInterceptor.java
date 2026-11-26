package com.campus.message.config;

import com.campus.common.utils.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

import java.security.Principal;

/**
 * WebSocket STOMP 连接认证拦截器
 * 从CONNECT帧的Header中提取JWT Token进行校验
 */
@Slf4j
@Component
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
            String token = accessor.getFirstNativeHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }

            if (token != null && JwtUtil.validateToken(token, jwtSecret)) {
                Long userId = JwtUtil.getUserId(token, jwtSecret);
                String username = JwtUtil.getUsername(token, jwtSecret);
                // 设置用户身份
                accessor.setUser(new StompPrincipal(userId, username));
                log.debug("WebSocket 认证成功: userId={}, username={}", userId, username);
            } else {
                log.warn("WebSocket 认证失败: token无效");
                throw new SecurityException("WebSocket认证失败: Token无效或已过期");
            }
        }

        // CONNECTED/DISCONNECT 事件由 ApplicationListener 处理
        return message;
    }

    /**
     * STOMP 连接的用户主体
     */
    public record StompPrincipal(Long userId, String username) implements Principal {
        @Override
        public String getName() {
            return String.valueOf(userId);
        }
    }
}
