package com.campus.goods.mq;

/**
 * 库存扣减MQ配置
 * 只配置交换机、队列和绑定关系
 * 消息转换器配置请参考 RabbitMQConfig
 */
import com.campus.common.constant.CommonConstants;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StockMqConfig {

    /**
     * 库存扣减交换机
     */
    @Bean
    public DirectExchange stockExchange() {
        return new DirectExchange(CommonConstants.STOCK_EXCHANGE, true, false);
    }

    /**
     * 库存扣减队列
     */
    @Bean
    public Queue stockDeductQueue() {
        return QueueBuilder.durable(CommonConstants.STOCK_DEDUCT_QUEUE)
                .withArgument("x-dead-letter-exchange", CommonConstants.STOCK_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", "stock.deduct.retry")
                .build();
    }

    /**
     * 绑定队列到交换机
     */
    @Bean
    public Binding stockDeductBinding() {
        return BindingBuilder.bind(stockDeductQueue())
                .to(stockExchange())
                .with(CommonConstants.STOCK_DEDUCT_KEY);
    }

    /** 重投仍失败的消息停放队列 */
    @Bean
    public Queue stockDeductRetryQueue() {
        return QueueBuilder.durable("campus.stock.deduct.retry.queue").build();
    }

    @Bean
    public Binding stockDeductRetryBinding() {
        return BindingBuilder.bind(stockDeductRetryQueue())
                .to(stockExchange())
                .with("stock.deduct.retry");
    }
}
