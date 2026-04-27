package com.campus.user;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

/**
 * Redis连接测试类
 * 用于验证Redis连接是否正常
 */
@Component
public class RedisConnectionTest implements CommandLineRunner {

    @Value("${spring.redis.host:localhost}")
    private String redisHost;

    @Value("${spring.redis.port:6379}")
    private Integer redisPort;

    private final RedisTemplate<String, Object> redisTemplate;

    public RedisConnectionTest(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void run(String... args) {
        System.out.println("========================================");
        System.out.println("开始测试 Redis 连接...");
        System.out.println("配置的主机: " + redisHost);
        System.out.println("配置的端口: " + redisPort);
        System.out.println("========================================");

        try {
            // 测试连接
            redisTemplate.opsForValue().set("test:connection", "success");
            String value = (String) redisTemplate.opsForValue().get("test:connection");
            
            if ("success".equals(value)) {
                System.out.println("✅ Redis 连接测试成功！");
                System.out.println("✅ 可以正常读写数据");
                
                // 清理测试数据
                redisTemplate.delete("test:connection");
            } else {
                System.out.println("❌ Redis 连接测试失败：读取的数据不匹配");
            }
        } catch (Exception e) {
            System.out.println("❌ Redis 连接测试失败！");
            System.out.println("错误信息: " + e.getMessage());
            System.out.println("\n请检查：");
            System.out.println("1. Redis服务是否启动");
            System.out.println("2. 网络是否通畅: ping " + redisHost);
            System.out.println("3. 防火墙是否开放 " + redisPort + " 端口");
            System.out.println("4. Redis是否允许远程连接（bind配置）");
        }
        
        System.out.println("========================================");
    }
}
