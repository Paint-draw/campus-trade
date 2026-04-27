package com.campus.goods.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Redis 配置验证器
 * 启动时打印实际使用的 Redis 配置
 */
@Slf4j
@Component
public class RedisConfigValidator implements CommandLineRunner {

    @Value("${spring.redis.host:localhost}")
    private String redisHost;

    @Value("${spring.redis.port:6379}")
    private Integer redisPort;

    @Value("${spring.redis.database:0}")
    private Integer redisDatabase;

    @Override
    public void run(String... args) {
        log.info("========================================");
        log.info("实际使用的 Redis 配置:");
        log.info("  Host: {}", redisHost);
        log.info("  Port: {}", redisPort);
        log.info("  Database: {}", redisDatabase);
        log.info("========================================");
        
        if ("localhost".equals(redisHost) || "127.0.0.1".equals(redisHost)) {
            log.error("⚠️ 警告：Redis 配置为 localhost，但您的 Redis 在虚拟机中！");
            log.error("请检查 application.yml 中的 spring.redis.host 配置");
        } else {
            log.info("✅ Redis 配置正确");
        }
    }
}
