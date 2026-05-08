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

    private DefaultRedisScript<Long> deductStockScript;
    private DefaultRedisScript<Long> rollbackStockScript;

    @PostConstruct
    public void init() {
        // 加载扣减库存Lua脚本
        deductStockScript = new DefaultRedisScript<>();
        deductStockScript.setScriptSource(new ResourceScriptSource(new ClassPathResource("lua/deduct_stock.lua")));
        deductStockScript.setResultType(Long.class);

        // 加载回滚库存Lua脚本
        rollbackStockScript = new DefaultRedisScript<>();
        rollbackStockScript.setScriptSource(new ResourceScriptSource(new ClassPathResource("lua/rollback_stock.lua")));
        rollbackStockScript.setResultType(Long.class);
    }

    @Override
    public void initStock(Long goodsId, Integer stock) {
        String key = CommonConstants.STOCK_KEY_PREFIX + goodsId;
        stringRedisTemplate.opsForValue().set(key, String.valueOf(stock));
        log.info("初始化商品库存到Redis: goodsId={}, stock={}", goodsId, stock);
    }

    @Override
    public Long deductStock(Long goodsId, Long orderId, Long userId, Integer quantity) {
        String stockKey = CommonConstants.STOCK_KEY_PREFIX + goodsId;
        String orderKey = CommonConstants.STOCK_LOCK_KEY_PREFIX + orderId;

        try {
            Long result = stringRedisTemplate.execute(
                    deductStockScript,
                    Arrays.asList(stockKey, orderKey),
                    String.valueOf(quantity),
                    String.valueOf(orderId),
                    String.valueOf(userId)
            );

            if (result == null) {
                log.warn("库存Key不存在，尝试从DB初始化: goodsId={}", goodsId);
                Goods goods = goodsMapper.selectById(goodsId);
                if (goods != null) {
                    initStock(goodsId, goods.getStock());
                    result = stringRedisTemplate.execute(
                            deductStockScript,
                            Arrays.asList(stockKey, orderKey),
                            String.valueOf(quantity),
                            String.valueOf(orderId),
                            String.valueOf(userId)
                    );
                }
            }

            if (result == null) {
                log.error("库存初始化失败: goodsId={}", goodsId);
                throw new RuntimeException("库存数据异常");
            }

            if (result == -1) {
                log.warn("库存不足: goodsId={}, quantity={}", goodsId, quantity);
                return -1L;
            } else if (result == -2) {
                log.warn("重复扣减库存: goodsId={}, orderId={}", goodsId, orderId);
                return -2L;
            }

            log.info("扣减库存成功: goodsId={}, orderId={}, 剩余库存={}", goodsId, orderId, result);
            return result;
        } catch (Exception e) {
            log.error("扣减库存异常: goodsId={}, orderId={}", goodsId, orderId, e);
            throw new RuntimeException("扣减库存失败", e);
        }
    }

    @Override
    public Long rollbackStock(Long goodsId, Long orderId, Integer quantity) {
        String stockKey = CommonConstants.STOCK_KEY_PREFIX + goodsId;
        String orderKey = CommonConstants.STOCK_LOCK_KEY_PREFIX + orderId;

        try {
            Long result = stringRedisTemplate.execute(
                    rollbackStockScript,
                    Arrays.asList(stockKey, orderKey),
                    String.valueOf(quantity),
                    String.valueOf(orderId)
            );

            if (result == null) {
                log.warn("回滚库存：Key不存在，跳过: goodsId={}, orderId={}", goodsId, orderId);
                return 0L;
            }

            if (result == -1) {
                log.warn("没有扣减记录，无需回滚: goodsId={}, orderId={}", goodsId, orderId);
                return -1L;
            }

            log.info("回滚库存成功: goodsId={}, orderId={}, 恢复后库存={}", goodsId, orderId, result);
            return result;
        } catch (Exception e) {
            log.error("回滚库存异常: goodsId={}, orderId={}", goodsId, orderId, e);
            throw new RuntimeException("回滚库存失败", e);
        }
    }

    @Override
    public Integer getStock(Long goodsId) {
        try {
            String key = CommonConstants.STOCK_KEY_PREFIX + goodsId;
            String stock = stringRedisTemplate.opsForValue().get(key);
            if (stock == null) {
                // 如果Redis中没有，从数据库加载
                Goods goods = goodsMapper.selectById(goodsId);
                if (goods != null) {
                    initStock(goodsId, goods.getStock());
                    return goods.getStock();
                }
                return 0;
            }
            return Integer.parseInt(stock);
        } catch (Exception e) {
            // Redis 连接失败时，降级到数据库
            log.warn("⚠️ Redis连接失败，降级到数据库获取库存: goodsId={}, 错误: {}", 
                    goodsId, e.getMessage());
            log.debug("Redis连接详细错误", e);
            Goods goods = goodsMapper.selectById(goodsId);
            if (goods != null) {
                return goods.getStock();
            }
            return 0;
        }
    }

    @Override
    public void syncStockToDb(Long goodsId) {
        Integer stock = getStock(goodsId);
        // 先查出完整对象，避免 updateById 覆盖其他字段为 null
        Goods goods = goodsMapper.selectById(goodsId);
        if (goods == null) {
            log.warn("同步库存失败，商品不存在: goodsId={}", goodsId);
            return;
        }
        goods.setStock(stock);
        goodsMapper.updateById(goods);
        log.info("同步库存到数据库: goodsId={}, stock={}", goodsId, stock);
        
        // 如果库存为0，自动下架商品
        if (stock != null && stock == 0) {
            goodsMapper.autoOffShelf(goodsId);
            log.info("库存为0，自动下架商品: goodsId={}", goodsId);
        }
    }
}
