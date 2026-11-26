package com.campus.order.config;

import com.campus.common.constant.CommonConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class RabbitMQConfig {

    /* ============ Exchange ============ */
    @Bean
    public TopicExchange orderExchange() {
        return ExchangeBuilder.topicExchange(CommonConstants.ORDER_EXCHANGE)
                .durable(true).build();
    }

    @Bean
    public TopicExchange messageExchange() {
        return ExchangeBuilder.topicExchange(CommonConstants.MESSAGE_EXCHANGE)
                .durable(true).build();
    }

    @Bean
    public DirectExchange stockExchange() {
        return ExchangeBuilder.directExchange(CommonConstants.STOCK_EXCHANGE)
                .durable(true).build();
    }

    /* ============ Queue ============ */
    @Bean
    public Queue orderCreateQueue() {
        return QueueBuilder.durable(CommonConstants.ORDER_CREATE_QUEUE).build();
    }

    @Bean
    public Queue orderPayQueue() {
        return QueueBuilder.durable(CommonConstants.ORDER_PAY_QUEUE).build();
    }

    @Bean
    public Queue orderCancelQueue() {
        return QueueBuilder.durable(CommonConstants.ORDER_CANCEL_QUEUE).build();
    }

    @Bean
    public Queue stockSyncQueue() {
        return QueueBuilder.durable(CommonConstants.STOCK_DEDUCT_QUEUE)
                .withArgument("x-dead-letter-exchange", CommonConstants.STOCK_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", "stock.deduct.retry")
                .build();
    }

    /* ============ Binding ============ */
    @Bean
    public Binding orderCreateBinding() {
        return BindingBuilder.bind(orderCreateQueue())
                .to(orderExchange()).with(CommonConstants.ORDER_CREATE_KEY);
    }

    @Bean
    public Binding orderPayBinding() {
        return BindingBuilder.bind(orderPayQueue())
                .to(orderExchange()).with(CommonConstants.ORDER_PAY_KEY);
    }

    @Bean
    public Binding orderCancelBinding() {
        return BindingBuilder.bind(orderCancelQueue())
                .to(orderExchange()).with(CommonConstants.ORDER_CANCEL_KEY);
    }

    @Bean
    public Binding stockSyncBinding() {
        return BindingBuilder.bind(stockSyncQueue())
                .to(stockExchange()).with(CommonConstants.STOCK_DEDUCT_KEY);
    }

    /* ============ Message Converter ============ */
    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        template.setMandatory(true);
        
        // 配置消息发送确认回调
        template.setConfirmCallback((correlationData, ack, cause) -> {
            if (ack) {
            } else {
                log.error("[RabbitMQ] 消息发送失败到Broker: {}, 原因: {}", correlationData, cause);
            }
        });
        
        // 配置消息返回回调（消息未路由到队列时触发）
        template.setReturnsCallback(returned -> {
            log.error("[RabbitMQ] 消息未路由到队列: exchange={}, routingKey={}, message={}", 
                    returned.getExchange(), returned.getRoutingKey(), returned.getMessage());
        });
        
        return template;
    }
}
