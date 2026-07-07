package com.campus.common.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 分页插件配置
 * <p>
 * 双 Bean 策略确保分页拦截器一定生效：
 * 1. PaginationInnerInterceptor 注册为 Bean → 满足自动配置的 {@code @ConditionalOnBean}
 * 2. MybatisPlusInterceptor 显式注入 PaginationInnerInterceptor → 无论自动配置是否创建都一定包含分页拦截器
 * 3. 自动配置的 {@code @ConditionalOnMissingBean(MybatisPlusInterceptor.class)} 检测到已有 Bean 则跳过
 */
@Slf4j
@Configuration
public class MybatisPlusConfig {

    @Bean
    public PaginationInnerInterceptor paginationInnerInterceptor() {
        log.info("✅ MyBatis-Plus 分页拦截器 Bean 已注册");
        return new PaginationInnerInterceptor(DbType.MYSQL);
    }

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor(PaginationInnerInterceptor paginationInnerInterceptor) {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(paginationInnerInterceptor);
        log.info("✅ MybatisPlusInterceptor 已装配 PaginationInnerInterceptor");
        return interceptor;
    }
}
