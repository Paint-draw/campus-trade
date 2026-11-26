package com.campus.order.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.order.entity.Order;
import com.campus.order.feign.GoodsFeignClient;
import com.campus.order.mapper.OrderMapper;
import com.campus.order.service.OutboxService;
import com.campus.order.service.SeckillService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 补偿任务 — 三个定时器保证最终一致性
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderCompensationTask {

    private final OutboxService outboxService;
    private final OrderMapper orderMapper;
    private final SeckillService seckillService;
    private final GoodsFeignClient goodsFeignClient;

    /** 每10秒投递 Outbox 消息（库存同步/订单通知） */
    @Scheduled(fixedDelay = 10_000)
    public void processOutbox() {
        int count = outboxService.processPending();
        if (count > 0) log.info("[补偿] 处理outbox: {}条", count);
    }

    /** 每2分钟取消超时未支付订单并释放库存 */
    @Scheduled(fixedDelay = 120_000)
    public void cancelTimeoutOrders() {
        LocalDateTime deadline = LocalDateTime.now().minusMinutes(30);
        List<Order> timeout = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .in(Order::getStatus, 0, 1)
                .lt(Order::getCreateTime, deadline));

        for (Order order : timeout) {
            try {
                order.setStatus(4);
                orderMapper.updateById(order);
                // 释放Redis预扣库存
                seckillService.releaseSeckill(order.getBuyerId(), order.getGoodsId());
                // 同步库存到MySQL
                try { goodsFeignClient.syncStock(order.getGoodsId()); } catch (Exception e) { log.error("同步库存失败", e); }
                log.info("[补偿] 超时取消: orderNo={}", order.getOrderNo());
            } catch (Exception e) {
                log.error("[补偿] 取消失败: orderNo={}", order.getOrderNo(), e);
            }
        }
        if (!timeout.isEmpty()) log.info("[补偿] 超时取消: {}单", timeout.size());
    }

    /** 每5分钟全量同步 Redis 库存到 MySQL（兜底） */
    @Scheduled(fixedDelay = 300_000)
    public void syncStockToDb() {
        // 收集所有进行中订单涉及的商品ID，触发库存同步
        java.util.List<Order> active = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .in(Order::getStatus, 0, 1, 2));
        java.util.Set<Long> goodsIds = active.stream()
                .map(Order::getGoodsId)
                .collect(java.util.stream.Collectors.toSet());
        int synced = 0;
        for (Long goodsId : goodsIds) {
            try {
                goodsFeignClient.syncStock(goodsId);
                synced++;
            } catch (Exception e) {
                log.warn("[补偿] 同步库存失败: goodsId={}", goodsId, e.getMessage());
            }
        }
        if (synced > 0) log.info("[补偿] 同步库存完成: {}/{} 商品", synced, goodsIds.size());
    }
}
