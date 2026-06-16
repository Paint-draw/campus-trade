package com.campus.order.service;

import com.campus.common.constant.CommonConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scripting.support.ResourceScriptSource;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.Arrays;

/**
 * 秒杀服务 — 直连 Redis Lua 原子预扣，不走 Feign，0.1ms 延迟
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SeckillService {

    @org.springframework.beans.factory.annotation.Qualifier("seckillRedisTemplate")
    private final StringRedisTemplate seckillRedisTemplate;

    private DefaultRedisScript<String> seckillScript;

    @PostConstruct
    public void init() {
        seckillScript = new DefaultRedisScript<>();
        seckillScript.setScriptSource(new ResourceScriptSource(new ClassPathResource("lua/seckill.lua")));
        seckillScript.setResultType(String.class);
    }

    public Long trySeckill(Long userId, Long goodsId) {
        String stockKey = CommonConstants.STOCK_KEY_PREFIX + goodsId;
        String userKey = "seckill:user:" + goodsId + ":" + userId;
        String orderListKey = "seckill:orders";

        String raw = seckillRedisTemplate.execute(
                seckillScript,
                Arrays.asList(stockKey, userKey, orderListKey),
                "1", String.valueOf(userId), String.valueOf(goodsId),
                String.valueOf(System.currentTimeMillis()));

        Long result = parseLong(raw);
        log.info("[秒杀] userId={}, goodsId={}, stockKey={}, result={}, raw={}", userId, goodsId, stockKey, result, raw);
        if (result == null) log.error("[秒杀] Lua返回null，可能是Redis连接问题或stockKey不存在: stockKey={}", stockKey);
        return result;
    }

    private Long parseLong(String s) {
        if (s == null || s.isEmpty()) return null;
        try { return Long.parseLong(s.trim()); } catch (NumberFormatException e) { return null; }
    }

    /** 仅删除用户锁（订单完成时调用，不归还库存） */
    public void deleteUserLock(Long userId, Long goodsId) {
        String userKey = "seckill:user:" + goodsId + ":" + userId;
        seckillRedisTemplate.delete(userKey);
        log.info("[秒杀] 删除用户锁: userId={}, goodsId={}", userId, goodsId);
    }

    /** 释放秒杀预扣（取消订单时调用，归还库存+删锁） */
    public Long releaseSeckill(Long userId, Long goodsId) {
        String stockKey = CommonConstants.STOCK_KEY_PREFIX + goodsId;
        String userKey = "seckill:user:" + goodsId + ":" + userId;

        if (Boolean.TRUE.equals(seckillRedisTemplate.hasKey(userKey))) {
            seckillRedisTemplate.opsForValue().increment(stockKey, 1);
            seckillRedisTemplate.delete(userKey);
            log.info("[秒杀] 释放库存: userId={}, goodsId={}", userId, goodsId);
        }
        String stock = seckillRedisTemplate.opsForValue().get(stockKey);
        return stock != null ? Long.parseLong(stock) : 0L;
    }

    /** 获取库存（从Goods的Redis DB直读） */
    public Integer getStock(Long goodsId) {
        String key = CommonConstants.STOCK_KEY_PREFIX + goodsId;
        String stock = seckillRedisTemplate.opsForValue().get(key);
        return stock != null ? Integer.parseInt(stock) : null;
    }

    /** 初始化库存（商品发布时由Goods调用，这里提供备用） */
    public void initStock(Long goodsId, Integer stock) {
        seckillRedisTemplate.opsForValue().set(
                CommonConstants.STOCK_KEY_PREFIX + goodsId, String.valueOf(stock));
    }
}
