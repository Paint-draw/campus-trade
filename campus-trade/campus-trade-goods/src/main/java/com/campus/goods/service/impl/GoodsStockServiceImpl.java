package com.campus.goods.service.impl;

import com.campus.common.constant.CommonConstants;
import com.campus.goods.entity.Goods;
import com.campus.goods.mapper.GoodsMapper;
import com.campus.goods.service.GoodsStockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scripting.support.ResourceScriptSource;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.Arrays;

@Slf4j
@Service
@RequiredArgsConstructor
public class GoodsStockServiceImpl implements GoodsStockService {

    private final StringRedisTemplate stringRedisTemplate;
    private final GoodsMapper goodsMapper;

    private DefaultRedisScript<String> deductStockScript;
    private DefaultRedisScript<String> rollbackStockScript;

    @PostConstruct
    public void init() {
        deductStockScript = new DefaultRedisScript<>();
        deductStockScript.setScriptSource(new ResourceScriptSource(new ClassPathResource("lua/deduct_stock.lua")));
        deductStockScript.setResultType(String.class);

        rollbackStockScript = new DefaultRedisScript<>();
        rollbackStockScript.setScriptSource(new ResourceScriptSource(new ClassPathResource("lua/rollback_stock.lua")));
        rollbackStockScript.setResultType(String.class);
    }

    @Override
    public void initStock(Long goodsId, Integer stock) {
        String key = CommonConstants.STOCK_KEY_PREFIX + goodsId;
        stringRedisTemplate.opsForValue().set(key, String.valueOf(stock));
        log.debug("初始化商品库存到Redis: goodsId={}, stock={}", goodsId, stock);
    }

    @Override
    public Long deductStock(Long goodsId, Long orderId, Long userId, Integer quantity) {
        String stockKey = CommonConstants.STOCK_KEY_PREFIX + goodsId;
        String orderKey = CommonConstants.STOCK_LOCK_KEY_PREFIX + orderId;

        try {
            Long result = toLong(stringRedisTemplate.execute(
                    deductStockScript, Arrays.asList(stockKey, orderKey),
                    String.valueOf(quantity), String.valueOf(orderId), String.valueOf(userId)));

            if (result == null || result == -3L) {
                Goods goods = goodsMapper.selectById(goodsId);
                if (goods != null && goods.getStock() != null) {
                    initStock(goodsId, goods.getStock());
                    stringRedisTemplate.delete(orderKey);
                    result = toLong(stringRedisTemplate.execute(
                            deductStockScript, Arrays.asList(stockKey, orderKey),
                            String.valueOf(quantity), String.valueOf(orderId), String.valueOf(userId)));
                }
            }

            if (result == null) { log.error("库存初始化失败: goodsId={}", goodsId); return 0L; }
            return result;
        } catch (Exception e) {
            log.error("扣减库存异常: goodsId={}, orderId={}", goodsId, orderId, e);
            return 0L;
        }
    }

    @Override
    public Long rollbackStock(Long goodsId, Long orderId, Integer quantity) {
        String stockKey = CommonConstants.STOCK_KEY_PREFIX + goodsId;
        String orderKey = CommonConstants.STOCK_LOCK_KEY_PREFIX + orderId;

        try {
            Long result = toLong(stringRedisTemplate.execute(
                    rollbackStockScript, Arrays.asList(stockKey, orderKey),
                    String.valueOf(quantity), String.valueOf(orderId)));
            return result != null ? result : 0L;
        } catch (Exception e) {
            log.error("回滚库存异常: goodsId={}, orderId={}", goodsId, orderId, e);
            return 0L;
        }
    }

    private Long toLong(String s) {
        if (s == null || s.isEmpty()) return null;
        try { return Long.parseLong(s.trim()); } catch (NumberFormatException e) { return null; }
    }

    @Override
    public Integer getStock(Long goodsId) {
        try {
            String key = CommonConstants.STOCK_KEY_PREFIX + goodsId;
            String stock = stringRedisTemplate.opsForValue().get(key);
            if (stock == null) {
                // Redis缺失时从MySQL加载，用setIfAbsent避免覆盖正在扣减的值
                Goods goods = goodsMapper.selectById(goodsId);
                if (goods != null) {
                    stringRedisTemplate.opsForValue().setIfAbsent(key, String.valueOf(goods.getStock()));
                    return goods.getStock();
                }
                return 0;
            }
            return Integer.parseInt(stock);
        } catch (Exception e) {
            // Redis 连接失败时，降级到数据库
            log.warn("⚠️ Redis连接失败，降级到数据库获取库存: goodsId={}, 错误: {}", 
                    goodsId, e.getMessage());
            Goods goods = goodsMapper.selectById(goodsId);
            if (goods != null) {
                return goods.getStock();
            }
            return 0;
        }
    }

    @Override
    public boolean syncStockToDb(Long goodsId) {
        // 先查出完整对象，避免 updateById 覆盖其他字段为 null
        Goods goods = goodsMapper.selectById(goodsId);
        if (goods == null) {
            // 商品已删除：清掉可能残留的库存 key，避免后续反复扫描
            stringRedisTemplate.delete(CommonConstants.STOCK_KEY_PREFIX + goodsId);
            log.debug("跳过库存同步，商品已删除: goodsId={}", goodsId);
            return false;
        }
        Integer stock = getStock(goodsId);
        goods.setStock(stock);
        goodsMapper.updateById(goods);
        log.debug("同步库存到数据库: goodsId={}, stock={}", goodsId, stock);

        // 如果库存为0，自动下架商品
        if (stock != null && stock == 0) {
            goodsMapper.autoOffShelf(goodsId);
            log.info("库存为0，自动下架商品: goodsId={}", goodsId);
        }
        return true;
    }
}
