package com.campus.goods.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Redis 配置检查 — 仅在配置异常时打印警告
 */
@Slf4j
@Component
public class RedisConfigValidator implements CommandLineRunner {

    @Value("${spring.redis.host:localhost}")
    private String redisHost;

    @Override
    public void run(String... args) {
        if ("localhost".equals(redisHost) || "127.0.0.1".equals(redisHost)) {
            log.error("Redis 配置为 {}，请检查 Nacos 或 application.yml 中的 spring.redis.host", redisHost);
        }
    }
}
