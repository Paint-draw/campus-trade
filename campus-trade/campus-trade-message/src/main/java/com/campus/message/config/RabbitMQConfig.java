package com.campus.message.config;

import com.campus.common.constant.CommonConstants;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean
    public TopicExchange orderExchange() {
        return ExchangeBuilder.topicExchange(CommonConstants.ORDER_EXCHANGE).durable(true).build();
    }

    @Bean
    public TopicExchange messageExchange() {
        return ExchangeBuilder.topicExchange(CommonConstants.MESSAGE_EXCHANGE).durable(true).build();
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
    public Queue orderCreateQueue() {
        return QueueBuilder.durable(CommonConstants.ORDER_CREATE_QUEUE).build();
    }

    // TODO: 聊天消息队列 - 暂时未使用，等实现WebSocket聊天功能时再启用
    // @Bean
    // public Queue chatMessageQueue() {
    //     return QueueBuilder.durable(CommonConstants.CHAT_MESSAGE_QUEUE).build();
    // }

    @Bean
    public Binding orderPayBinding() {
        return BindingBuilder.bind(orderPayQueue()).to(orderExchange()).with(CommonConstants.ORDER_PAY_KEY);
    }

    @Bean
    public Binding orderCancelBinding() {
        return BindingBuilder.bind(orderCancelQueue()).to(orderExchange()).with(CommonConstants.ORDER_CANCEL_KEY);
    }

    @Bean
    public Binding orderCreateBinding() {
        return BindingBuilder.bind(orderCreateQueue()).to(orderExchange()).with(CommonConstants.ORDER_CREATE_KEY);
    }

    // TODO: 聊天消息队列绑定 - 暂时未使用
    // @Bean
    // public Binding chatMessageBinding() {
    //     return BindingBuilder.bind(chatMessageQueue()).to(messageExchange()).with(CommonConstants.CHAT_MESSAGE_KEY);
    // }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory factory) {
        RabbitTemplate t = new RabbitTemplate(factory);
        t.setMessageConverter(messageConverter());
        return t;
    }
}
