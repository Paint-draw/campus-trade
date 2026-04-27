package com.campus.search.mq;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 商品 ES 同步 MQ 配置（Search 服务）
 */
@Slf4j
@Configuration
public class GoodsEsSyncMQConfig {

    /**
     * 交换机
     */
    public static final String GOODS_ES_EXCHANGE = "goods.es.sync.exchange";

    /**
     * 队列
     */
    public static final String GOODS_ES_QUEUE = "goods.es.sync.queue";

    /**
     * 路由键
     */
    public static final String GOODS_ES_ROUTING_KEY = "goods.es.sync.key";

    /**
     * 死信交换机
     */
    public static final String GOODS_ES_DLX_EXCHANGE = "goods.es.dlx.exchange";

    /**
     * 死信队列
     */
    public static final String GOODS_ES_DLX_QUEUE = "goods.es.dlx.queue";

    /**
     * 创建交换机
     */
    @Bean
    public Exchange goodsEsExchange() {
        log.info("[Search服务-ES同步] 声明交换机: {}", GOODS_ES_EXCHANGE);
        return ExchangeBuilder.topicExchange(GOODS_ES_EXCHANGE).durable(true).build();
    }

    /**
     * 创建队列
     */
    @Bean
    public Queue goodsEsQueue() {
        log.info("[Search服务-ES同步] 声明队列: {}", GOODS_ES_QUEUE);
        return QueueBuilder.durable(GOODS_ES_QUEUE)
                .withArgument("x-dead-letter-exchange", GOODS_ES_DLX_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", "goods.es.dlx.key")
                .build();
    }

    /**
     * 绑定队列到交换机
     */
    @Bean
    public Binding goodsEsBinding() {
        log.info("[Search服务-ES同步] 绑定队列: {} -> {}", GOODS_ES_QUEUE, GOODS_ES_EXCHANGE);
        return BindingBuilder.bind(goodsEsQueue())
                .to(goodsEsExchange())
                .with(GOODS_ES_ROUTING_KEY)
                .noargs();
    }

    /**
     * 创建死信交换机
     */
    @Bean
    public Exchange goodsEsDlxExchange() {
        log.info("[Search服务-ES同步] 声明死信交换机: {}", GOODS_ES_DLX_EXCHANGE);
        return ExchangeBuilder.directExchange(GOODS_ES_DLX_EXCHANGE).durable(true).build();
    }

    /**
     * 创建死信队列
     */
    @Bean
    public Queue goodsEsDlxQueue() {
        log.info("[Search服务-ES同步] 声明死信队列: {}", GOODS_ES_DLX_QUEUE);
        return QueueBuilder.durable(GOODS_ES_DLX_QUEUE).build();
    }

    /**
     * 绑定死信队列
     */
    @Bean
    public Binding goodsEsDlxBinding() {
        log.info("[Search服务-ES同步] 绑定死信队列: {} -> {}", GOODS_ES_DLX_QUEUE, GOODS_ES_DLX_EXCHANGE);
        return BindingBuilder.bind(goodsEsDlxQueue())
                .to(goodsEsDlxExchange())
                .with("goods.es.dlx.key")
                .noargs();
    }
}
