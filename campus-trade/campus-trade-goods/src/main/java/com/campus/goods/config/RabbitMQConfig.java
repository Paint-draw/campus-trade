package com.campus.goods.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.boot.autoconfigure.amqp.SimpleRabbitListenerContainerFactoryConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * RabbitMQ 全局配置
 * 配置消息转换器为 JSON，确保消息能正确序列化和反序列化
 */
@Slf4j
@Configuration
public class RabbitMQConfig {

    /**
     * JSON 消息转换器
     */
    @Bean
    @Primary
    public Jackson2JsonMessageConverter jsonMessageConverter() {
        log.info("[RabbitMQ配置] 创建 JSON 消息转换器");
        return new Jackson2JsonMessageConverter();
    }

    /**
     * 配置 RabbitTemplate 使用 JSON 转换器
     * 用于发送消息
     */
    @Bean
    @Primary
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         Jackson2JsonMessageConverter jsonMessageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter);
        template.setMandatory(true);
        
        // 配置消息发送确认回调
        template.setConfirmCallback((correlationData, ack, cause) -> {
            if (ack) {
                log.debug("[RabbitMQ] 消息发送成功到Broker: {}", correlationData);
            } else {
                log.error("[RabbitMQ] 消息发送失败到Broker: {}, 原因: {}", correlationData, cause);
            }
        });
        
        // 配置消息返回回调（消息未路由到队列时触发）
        template.setReturnsCallback(returned -> {
            log.error("[RabbitMQ] 消息未路由到队列: exchange={}, routingKey={}, message={}", 
                    returned.getExchange(), returned.getRoutingKey(), returned.getMessage());
        });
        
        log.info("[RabbitMQ配置] RabbitTemplate 配置完成，使用 JSON 消息转换器");
        return template;
    }

    /**
     * 配置消息监听容器工厂使用 JSON 转换器
     * 用于消费消息
     */
    @Bean
    @Primary
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            SimpleRabbitListenerContainerFactoryConfigurer configurer,
            Jackson2JsonMessageConverter jsonMessageConverter) {
        
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        configurer.configure(factory, connectionFactory);
        factory.setMessageConverter(jsonMessageConverter);
        
        log.info("[RabbitMQ配置] RabbitListenerContainerFactory 配置完成，使用 JSON 消息转换器");
        return factory;
    }
}
