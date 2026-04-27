package com.campus.search.mq;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Canal数据同步MQ配置
 * Canal监听MySQL binlog后，将变更消息发送到RabbitMQ
 */
@Configuration
public class CanalSyncMQConfig {

    // Canal交换�?
    public static final String CANAL_EXCHANGE = "canal.sync.exchange";

    // 商品表同步队�?
    public static final String GOODS_SYNC_QUEUE = "canal.goods.sync.queue";

    // 商品表路由键
    public static final String GOODS_ROUTING_KEY = "canal.goods.routing.key";

    /**
     * 声明Topic交换�?
     */
    @Bean
    public TopicExchange canalExchange() {
        return new TopicExchange(CANAL_EXCHANGE, true, false);
    }

    /**
     * 声明商品同步队列
     */
    @Bean
    public Queue goodsSyncQueue() {
        return QueueBuilder.durable(GOODS_SYNC_QUEUE)
                .withArgument("x-dead-letter-exchange", "canal.dlx.exchange")
                .withArgument("x-dead-letter-routing-key", "canal.dlx.routing.key")
                .build();
    }

    /**
     * 绑定商品队列到交换机
     */
    @Bean
    public Binding goodsSyncBinding() {
        return BindingBuilder.bind(goodsSyncQueue())
                .to(canalExchange())
                .with(GOODS_ROUTING_KEY);
    }

    /**
     * 死信交换�?
     */
    @Bean
    public DirectExchange canalDlxExchange() {
        return new DirectExchange("canal.dlx.exchange", true, false);
    }

    /**
     * 死信队列
     */
    @Bean
    public Queue canalDlxQueue() {
        return QueueBuilder.durable("canal.dlx.queue").build();
    }

    /**
     * 绑定死信队列
     */
    @Bean
    public Binding canalDlxBinding() {
        return BindingBuilder.bind(canalDlxQueue())
                .to(canalDlxExchange())
                .with("canal.dlx.routing.key");
    }
}
