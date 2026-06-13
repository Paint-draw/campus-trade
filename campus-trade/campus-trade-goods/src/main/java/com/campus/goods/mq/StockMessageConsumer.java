package com.campus.goods.mq;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 库存 MQ 消费者 —— 已禁用
 * 库存扣减/回滚已改为 GoodsController 同步执行 Redis Lua，
 * 该消费者不再处理 MQ 消息以避免竞态条件。
 */
@Slf4j
@Component
public class StockMessageConsumer {
    // @RabbitListener(queues = CommonConstants.STOCK_DEDUCT_QUEUE) — 已禁用
}
