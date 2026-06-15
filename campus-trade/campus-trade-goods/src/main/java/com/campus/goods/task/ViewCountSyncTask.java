package com.campus.goods.task;

import com.campus.common.constant.CommonConstants;
import com.campus.goods.mapper.GoodsMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * 浏览量和售出数 Redis → MySQL 定时同步任务
 *
 * 每 5 分钟将 Redis 中的 view/sold 计数批量刷入 MySQL，
 * 确保 Redis 意外清空后 MySQL 仍保留最近的数据快照。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ViewCountSyncTask {

    private final RedisTemplate<String, Object> redisTemplate;
    private final GoodsMapper goodsMapper;

    /** 每 5 分钟同步浏览量 */
    @Scheduled(fixedDelay = 300_000)
    public void syncViewCount() {
        Set<String> keys = redisTemplate.keys(CommonConstants.VIEW_COUNT_KEY + "*");
        if (keys == null || keys.isEmpty()) return;

        int count = 0;
        for (String key : keys) {
            try {
                String goodsIdStr = key.replace(CommonConstants.VIEW_COUNT_KEY, "");
                Long goodsId = Long.parseLong(goodsIdStr);
                Object val = redisTemplate.opsForValue().get(key);
                if (val != null) {
                    int views = Integer.parseInt(val.toString());
                    goodsMapper.syncViewCount(goodsId, views);
                    count++;
                }
            } catch (Exception e) {
                log.warn("[浏览同步] 失败: key={}, error={}", key, e.getMessage());
            }
        }
        if (count > 0) log.info("[浏览同步] 完成, 共同步 {} 个商品浏览量", count);
    }

    /** 每 5 分钟同步售出数 */
    @Scheduled(fixedDelay = 300_000)
    public void syncSoldCount() {
        Set<String> keys = redisTemplate.keys(CommonConstants.SOLD_COUNT_KEY + "*");
        if (keys == null || keys.isEmpty()) return;

        int count = 0;
        for (String key : keys) {
            try {
                String goodsIdStr = key.replace(CommonConstants.SOLD_COUNT_KEY, "");
                Long goodsId = Long.parseLong(goodsIdStr);
                Object val = redisTemplate.opsForValue().get(key);
                if (val != null) {
                    int sold = Integer.parseInt(val.toString());
                    goodsMapper.syncSoldCount(goodsId, sold);
                    count++;
                }
            } catch (Exception e) {
                log.warn("[售出同步] 失败: key={}, error={}", key, e.getMessage());
            }
        }
        if (count > 0) log.info("[售出同步] 完成, 共同步 {} 个商品售出数", count);
    }
}