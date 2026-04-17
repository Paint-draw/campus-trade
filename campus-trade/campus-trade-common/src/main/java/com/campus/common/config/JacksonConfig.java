package com.campus.common.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

/**
 * Jackson序列化配置
 * 解决雪花算法ID（Long类型）在前端精度丢失问题
 * 
 * 将Long类型序列化为String，避免JavaScript Number精度问题
 * JavaScript最大安全整数：2^53 - 1 = 9007199254740991
 * 雪花算法ID可能达到19位，超出此范围
 */
@Configuration
public class JacksonConfig {

    @Bean
    @ConditionalOnMissingBean(ObjectMapper.class)
    public ObjectMapper jacksonObjectMapper(Jackson2ObjectMapperBuilder builder) {
        ObjectMapper objectMapper = builder.createXmlMapper(false).build();
        
        // 创建模块，将Long类型序列化为String
        SimpleModule simpleModule = new SimpleModule();
        // Long对象类型
        simpleModule.addSerializer(Long.class, ToStringSerializer.instance);
        // Long基本类型
        simpleModule.addSerializer(Long.TYPE, ToStringSerializer.instance);
        
        objectMapper.registerModule(simpleModule);
        return objectMapper;
    }
}
