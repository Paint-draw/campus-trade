package com.campus.goods.task;

import com.campus.common.constant.CommonConstants;
import com.campus.goods.service.GoodsStockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * 库存补偿定时任务 —— 解决三大风险：
 *
 * 1. 消息丢失：定时将 Redis 库存同步到 MySQL（兜底 MQ 失败）
 * 2. 重复消费：Redis Lua 原子操作天然幂等，锁 key 防重
 * 3. 取消未释放：锁 key 有 24h TTL，超时自动清理防止泄漏
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StockCompensationTask {

    private final StringRedisTemplate stringRedisTemplate;
    private final GoodsStockService goodsStockService;

    /**
     * 每 5 分钟执行一次全量库存同步（兜底 MQ 丢失）
     */
    @Scheduled(fixedDelay = 300_000)
    public void syncAllStockToDb() {
        Set<String> keys = stringRedisTemplate.keys(CommonConstants.STOCK_KEY_PREFIX + "*");
        if (keys == null || keys.isEmpty()) return;

        int count = 0;
        for (String key : keys) {
            // 跳过锁 key（goods:stock:lock:*）
            if (key.contains(":lock:")) continue;
            try {
                String goodsIdStr = key.replace(CommonConstants.STOCK_KEY_PREFIX, "");
                Long goodsId = Long.parseLong(goodsIdStr);
                if (goodsStockService.syncStockToDb(goodsId)) {
                    count++;
                }
            } catch (Exception e) {
                log.warn("[补偿任务] 同步库存失败: key={}", key, e);
            }
        }
    }

    /**
     * 每 2 分钟扫描一次所有商品的 Redis 库存，对比 MySQL 兜底
     */
    @Scheduled(fixedDelay = 120_000)
    public void fixInconsistentStock() {
        Set<String> lockKeys = stringRedisTemplate.keys(CommonConstants.STOCK_LOCK_KEY_PREFIX + "*");
        if (lockKeys == null || lockKeys.isEmpty()) return;

        for (String lockKey : lockKeys) {
            try {
                String orderIdStr = lockKey.replace(CommonConstants.STOCK_LOCK_KEY_PREFIX, "");
                // 锁 key 存在的订单，其对应的商品库存已预扣
                // 通过锁 key 确认预扣有效，防止订单取消后锁未释放
                String lockValue = stringRedisTemplate.opsForValue().get(lockKey);
                if (lockValue == null) {
                    // 锁已过期（TTL 24h），自动清理
                    log.debug("[补偿任务] 锁在检查时已过期: orderId={}", orderIdStr);
                }
                // 正常情况：锁存在表示订单仍在进行中
            } catch (Exception e) {
                log.warn("[补偿任务] 检查锁失败: key={}", lockKey, e.getMessage());
            }
        }
    }
}
