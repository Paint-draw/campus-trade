package com.campus.search.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.amqp.support.converter.SimpleMessageConverter;
import org.springframework.boot.autoconfigure.amqp.SimpleRabbitListenerContainerFactoryConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * RabbitMQ 消息转换器配置
 * 配置JSON消息转换器，消息监听器会手动反序列化为本地类型
 */
@Slf4j
@Configuration
public class RabbitMQConfig {

    /**
     * 配置 JSON 消息转换器（用于发送消息）
     */
    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    /**
     * 配置 RabbitTemplate 使用 JSON 消息转换器，并启用发送确认
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        template.setMandatory(true);
        
        // 消息发送到 Broker 确认回调
        template.setConfirmCallback((correlationData, ack, cause) -> {
            if (ack) {
                log.debug("[Search-RabbitMQ] 消息发送成功到Broker: {}", correlationData);
            } else {
                log.error("[Search-RabbitMQ] 消息发送失败到Broker: {}, 原因: {}", correlationData, cause);
            }
        });
        
        // 消息未路由到队列回调
        template.setReturnsCallback(returned -> {
            log.error("[Search-RabbitMQ] 消息未路由到队列: exchange={}, routingKey={}, replyCode={}",
                    returned.getExchange(), returned.getRoutingKey(), returned.getReplyCode());
        });
        
        return template;
    }

    /**
     * 监听容器 — 直通原始字节，忽略消息头中的 __TypeId__
     * 反序列化由消费者手动 JSONUtil.toBean 完成
     */
    @Bean
    @Primary
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            SimpleRabbitListenerContainerFactoryConfigurer configurer) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        configurer.configure(factory, connectionFactory);
        factory.setMessageConverter(new SimpleMessageConverter());
        return factory;
    }
}
