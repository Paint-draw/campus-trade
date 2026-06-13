package com.campus.goods.mq;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static com.campus.common.constant.CommonConstants.*;

/**
 * 通知消息 MQ 配置
 */
@Slf4j
@Configuration
public class NotificationMQConfig {

    @Bean
    public Exchange notificationExchange() {
        return ExchangeBuilder.topicExchange(NOTIFICATION_EXCHANGE).durable(true).build();
    }

    @Bean
    public Queue notificationQueue() {
        return QueueBuilder.durable(NOTIFICATION_QUEUE)
                .withArgument("x-dead-letter-exchange", NOTIFICATION_EXCHANGE + ".dlx")
                .withArgument("x-dead-letter-routing-key", NOTIFICATION_KEY + ".dlx")
                .build();
    }

    @Bean
    public Binding notificationBinding() {
        return BindingBuilder.bind(notificationQueue())
                .to(notificationExchange())
                .with(NOTIFICATION_KEY)
                .noargs();
    }

    @Bean
    public Exchange notificationDlxExchange() {
        return ExchangeBuilder.directExchange(NOTIFICATION_EXCHANGE + ".dlx").durable(true).build();
    }

    @Bean
    public Queue notificationDlxQueue() {
        return QueueBuilder.durable(NOTIFICATION_QUEUE + ".dlx").build();
    }

    @Bean
    public Binding notificationDlxBinding() {
        return BindingBuilder.bind(notificationDlxQueue())
                .to(notificationDlxExchange())
                .with(NOTIFICATION_KEY + ".dlx")
                .noargs();
    }
}
