package com.campus.gateway.filter;

import com.campus.common.constant.CommonConstants;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 管理员鉴权过滤器 — 校验 /api/admin/** 路径需要 ADMIN 角色
 * 在 AuthGlobalFilter 之后执行（order = -50 > -100）
 */
@Slf4j
@Component
public class AdminAuthFilter implements GlobalFilter, Ordered {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().value();

        // 只拦截 /api/admin/ 开头的请求
        if (!path.startsWith("/api/admin/")) {
            return chain.filter(exchange);
        }
        // 公开精选列表无需管理员权限
        if (path.contains("/admin/featured/public")) {
            return chain.filter(exchange);
        }

        String role = request.getHeaders().getFirst(CommonConstants.USER_ROLE_HEADER);

        if (!"ADMIN".equalsIgnoreCase(role)) {
            log.warn("[管理员鉴权] 非管理员访问管理接口: path={}, role={}", path, role);
            return writeForbidden(exchange, "无权访问，需要管理员权限");
        }

        return chain.filter(exchange);
    }

    private Mono<Void> writeForbidden(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.FORBIDDEN);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = new HashMap<>();
        body.put("code", 403);
        body.put("message", message);
        body.put("data", null);

        byte[] bytes;
        try {
            bytes = objectMapper.writeValueAsBytes(body);
        } catch (JsonProcessingException e) {
            bytes = "{\"code\":403,\"message\":\"无权访问\"}".getBytes(StandardCharsets.UTF_8);
        }
        DataBuffer buffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return -50; // 在 AuthGlobalFilter (-100) 之后执行
    }
}
