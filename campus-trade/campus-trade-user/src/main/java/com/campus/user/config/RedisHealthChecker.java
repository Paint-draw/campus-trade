package com.campus.user.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * Redis 连接健康检查 — 启动时验证 Redis 连通性
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisHealthChecker implements CommandLineRunner {

    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public void run(String... args) {
        try {
            stringRedisTemplate.opsForValue().set("health:check", "1");
            stringRedisTemplate.delete("health:check");
            log.debug("Redis 连接正常");
        } catch (Exception e) {
            log.error("Redis 连接失败，请检查 Redis 是否启动及配置是否正确: {}", e.getMessage());
        }
    }
}
