package com.campus.order.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * 秒杀专用 Redis — 直连 Goods 的 Redis DB，Lua 原子预扣，0.1ms 延迟
 */
@Configuration
public class SeckillRedisConfig {

    @Value("${spring.redis.host}")
    private String host;
    @Value("${spring.redis.port:6379}")
    private int port;
    @Value("${spring.redis.password:}")
    private String password;

    @Bean("seckillRedisTemplate")
    public StringRedisTemplate seckillRedisTemplate() {
        RedisStandaloneConfiguration config = new RedisStandaloneConfiguration();
        config.setHostName(host);
        config.setPort(port);
        config.setPassword(password.isBlank() ? null : password);
        config.setDatabase(1);  // Goods 服务的库存 DB

        LettuceConnectionFactory factory = new LettuceConnectionFactory(config);
        factory.afterPropertiesSet();

        return new StringRedisTemplate(factory);
    }
}
