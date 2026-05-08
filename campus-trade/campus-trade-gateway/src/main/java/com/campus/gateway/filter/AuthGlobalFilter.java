package com.campus.gateway.filter;

import com.campus.common.constant.CommonConstants;
import com.campus.common.utils.JwtUtil;
import com.campus.gateway.config.WhiteListConfig;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * JWT 鉴权全局过滤器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    @Value("${jwt.secret}")
    private String jwtSecret;

    private final WhiteListConfig whiteListConfig;
    private final StringRedisTemplate stringRedisTemplate;

    private final AntPathMatcher pathMatcher = new AntPathMatcher();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().value();
        // 去掉 /api 前缀后匹配白名单（/api/user/register -> /user/register）
        String cleanPath = path.replaceFirst("^/api", "");

        // 白名单放行
        List<String> whiteList = whiteListConfig.getWhiteList();
        log.debug("[网关鉴权] 请求路径={}, 清洗后={}, 白名单={}", path, cleanPath, whiteList);
        if (whiteList != null) {
            for (String pattern : whiteList) {
                if (pathMatcher.match(pattern, cleanPath)) {
                    log.info("[网关鉴权] 白名单放行: {} 匹配 {}", cleanPath, pattern);
                    return chain.filter(exchange);
                }
            }
        }
        log.warn("[网关鉴权] 未匹配白名单，需要Token: path={}, cleanPath={}, whiteList={}", path, cleanPath, whiteList);

        // 获取 Token
        String token = request.getHeaders().getFirst(CommonConstants.TOKEN_HEADER);
        if (token != null && token.startsWith(CommonConstants.TOKEN_PREFIX)) {
            token = token.substring(CommonConstants.TOKEN_PREFIX.length());
        }

        if (token == null || token.isBlank()) {
            return writeUnauthorized(exchange, "未登录，请先登录");
        }

        // 验证 Token
        try {
            Claims claims = JwtUtil.parseToken(token, jwtSecret);
            Long userId = Long.valueOf(claims.get("userId").toString());
            String role = (String) claims.get("role");

            // 检查 Token 黑名单（登出/修改密码后失效）
            String blacklistKey = "user:token:" + userId;
            String cachedToken = stringRedisTemplate.opsForValue().get(blacklistKey);
            if (cachedToken != null && !token.equals(cachedToken)) {
                log.warn("[网关鉴权] Token已被登出失效: userId={}", userId);
                return writeUnauthorized(exchange, "Token已失效，请重新登录");
            }

            // 调试日志：输出从token中解析的用户ID
            log.info("[网关鉴权] 路径={}, userId={}, role={}", cleanPath, userId, role);

            // 将用户信息注入请求头，转发给下游服务
            ServerHttpRequest newRequest = request.mutate()
                    .header(CommonConstants.USER_ID_HEADER, String.valueOf(userId))
                    .header(CommonConstants.USER_ROLE_HEADER, role)
                    .build();
            return chain.filter(exchange.mutate().request(newRequest).build());
        } catch (Exception e) {
            log.warn("Token 解析失败: {}", e.getMessage());
            return writeUnauthorized(exchange, "Token无效或已过期");
        }
    }

    private Mono<Void> writeUnauthorized(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = new HashMap<>();
        body.put("code", 401);
        body.put("message", message);
        body.put("data", null);

        byte[] bytes;
        try {
            bytes = objectMapper.writeValueAsBytes(body);
        } catch (JsonProcessingException e) {
            bytes = "{\"code\":401,\"message\":\"未授权\"}".getBytes(StandardCharsets.UTF_8);
        }
        DataBuffer buffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
