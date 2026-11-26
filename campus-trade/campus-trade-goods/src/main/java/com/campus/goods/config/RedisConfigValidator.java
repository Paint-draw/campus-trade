package com.campus.goods.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * Redis 配置检查 — 仅在未配置 spring.redis.host 时提示
 */
@Slf4j
@Component
public class RedisConfigValidator implements CommandLineRunner {

    private final Environment environment;

    public RedisConfigValidator(Environment environment) {
        this.environment = environment;
    }

    @Override
    public void run(String... args) {
        if (!environment.containsProperty("spring.redis.host")) {
            log.warn("未配置 spring.redis.host，将使用 localhost");
        }
    }
}
