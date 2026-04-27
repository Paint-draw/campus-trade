package com.campus.user.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * Redis配置验证器
 * 用于诊断Redis连接问题，在服务启动时打印实际使用的配置
 */
@Slf4j
@Component
public class RedisConfigValidator implements CommandLineRunner {

    @Value("${spring.redis.host:localhost}")
    private String redisHost;

    @Value("${spring.redis.port:6379}")
    private Integer redisPort;

    @Value("${spring.redis.password:}")
    private String redisPassword;

    @Value("${spring.redis.database:0}")
    private Integer redisDatabase;

    private final Environment environment;

    public RedisConfigValidator(Environment environment) {
        this.environment = environment;
    }

    @Override
    public void run(String... args) {
        log.info("========================================");
        log.info("用户服务 - 实际使用的 Redis 配置:");
        log.info("  Host: {}", redisHost);
        log.info("  Port: {}", redisPort);
        log.info("  Password: {}", redisPassword.isEmpty() ? "(空)" : "***");
        log.info("  Database: {}", redisDatabase);
        log.info("========================================");
        
        // 打印所有属性源，帮助诊断配置来源
        log.info("配置来源诊断:");
        String[] activeProfiles = environment.getActiveProfiles();
        log.info("  Active Profiles: {}", activeProfiles.length > 0 ? String.join(",", activeProfiles) : "(none)");
        
        String[] propertySources = {
            "spring.redis.host",
            "spring.redis.port"
        };
        
        for (String source : propertySources) {
            try {
                Object value = environment.getProperty(source);
                log.info("  {} = {}", source, value);
            } catch (Exception e) {
                log.info("  {} = (无法获取)", source);
            }
        }
        
        if ("localhost".equals(redisHost) || "127.0.0.1".equals(redisHost)) {
            log.error("⚠️ 警告：Redis 配置为 localhost，但您的 Redis 在虚拟机中！");
            log.error("请检查以下配置：");
            log.error("  1. application.yml 中的 spring.redis.host");
            log.error("  2. Nacos 配置中心是否有覆盖配置");
            log.error("  3. 环境变量是否设置了 REDIS_HOST");
            log.error("  4. 启动参数是否包含 --spring.redis.host");
            log.error("  5. 是否有 bootstrap.yml 或 bootstrap.properties 文件");
        } else {
            log.info("✅ Redis 配置看起来正确");
            log.info("如果仍然连接失败，请检查：");
            log.info("  1. Redis 服务是否启动: redis-cli -h {} -p {} ping", redisHost, redisPort);
            log.info("  2. 防火墙是否开放 {} 端口", redisPort);
            log.info("  3. 网络是否通畅: ping {}", redisHost);
        }
    }
}
