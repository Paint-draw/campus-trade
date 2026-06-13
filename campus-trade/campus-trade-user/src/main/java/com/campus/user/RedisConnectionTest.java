package com.campus.user;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

/**
 * Redis 连接启动检查 — 仅在连接失败时打印错误
 */
@Slf4j
@Component
public class RedisConnectionTest implements CommandLineRunner {

    private final RedisTemplate<String, Object> redisTemplate;

    public RedisConnectionTest(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void run(String... args) {
        try {
            redisTemplate.opsForValue().set("test:connection", "1");
            redisTemplate.delete("test:connection");
        } catch (Exception e) {
            log.error("Redis 连接失败: {}", e.getMessage());
        }
    }
}
