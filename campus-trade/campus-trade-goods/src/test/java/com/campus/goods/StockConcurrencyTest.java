package com.campus.goods;

import com.campus.goods.service.GoodsStockService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 库存超卖并发测试
 * 测试目标：验证 Redis + Lua 脚本是否能防止超卖
 */
@Slf4j
@SpringBootTest
public class StockConcurrencyTest {

    @Autowired
    private GoodsStockService goodsStockService;

    private Long testGoodsId = 999999L; // 测试商品ID
    private Integer initialStock = 10;  // 初始库存
    private Integer threadCount = 50;   // 并发线程数

    @BeforeEach
    public void setup() {
        // 初始化测试库存
        goodsStockService.initStock(testGoodsId, initialStock);
        log.info("初始化商品库存: goodsId={}, stock={}", testGoodsId, initialStock);
    }

    /**
     * 测试1：高并发扣减库存
     * 预期结果：只有10个线程成功，其余失败
     */
    @Test
    public void testConcurrentDeductStock() throws InterruptedException {
        log.info("========== 开始并发扣减库存测试 ==========");
        log.info("初始库存: {}, 并发线程数: {}", initialStock, threadCount);

        CountDownLatch startLatch = new CountDownLatch(1); // 控制同时开始
        CountDownLatch endLatch = new CountDownLatch(threadCount); // 等待所有线程完成

        AtomicInteger successCount = new AtomicInteger(0); // 成功次数
        AtomicInteger failCount = new AtomicInteger(0);    // 失败次数
        AtomicInteger duplicateCount = new AtomicInteger(0); // 重复扣减次数

        // 创建线程池
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);

        long startTime = System.currentTimeMillis();

        // 提交并发任务
        for (int i = 0; i < threadCount; i++) {
            final int threadIndex = i;
            final Long orderId = 1000000L + i; // 每个线程不同的订单ID
            final Long userId = 1000L + i;

            executorService.submit(() -> {
                try {
                    // 等待所有线程准备就绪
                    startLatch.await();

                    // 执行库存扣减
                    Long result = goodsStockService.deductStock(
                            testGoodsId,
                            orderId,
                            userId,
                            1 // 每个订单购买1个
                    );

                    if (result >= 0) {
                        successCount.incrementAndGet();
                        log.info("线程{}扣减成功，剩余库存: {}", threadIndex, result);
                    } else if (result == -1) {
                        failCount.incrementAndGet();
                        log.info("线程{}扣减失败，库存不足", threadIndex);
                    } else if (result == -2) {
                        duplicateCount.incrementAndGet();
                        log.info("线程{}扣减失败，重复扣减", threadIndex);
                    }
                } catch (Exception e) {
                    log.error("线程{}执行异常", threadIndex, e);
                    failCount.incrementAndGet();
                } finally {
                    endLatch.countDown();
                }
            });
        }

        // 所有线程同时开始
        startLatch.countDown();

        // 等待所有线程完成
        endLatch.await();
        executorService.shutdown();

        long endTime = System.currentTimeMillis();

        // 输出测试结果
        log.info("========== 测试完成 ==========");
        log.info("总耗时: {} ms", endTime - startTime);
        log.info("成功扣减次数: {}", successCount.get());
        log.info("失败次数（库存不足）: {}", failCount.get());
        log.info("重复扣减次数: {}", duplicateCount.get());
        log.info("总请求数: {}", threadCount);

        // 验证结果
        int finalStock = goodsStockService.getStock(testGoodsId);
        log.info("最终库存: {}", finalStock);
        log.info("预期库存: {}", initialStock - successCount.get());

        // 断言验证
        assert successCount.get() == initialStock : 
                "超卖发生！成功次数(" + successCount.get() + ") != 初始库存(" + initialStock + ")";
        assert finalStock == 0 : 
                "库存不一致！最终库存(" + finalStock + ") != 0";
        assert successCount.get() + failCount.get() + duplicateCount.get() == threadCount :
                "统计错误！总次数不匹配";

        log.info("✅ 测试通过：未发生超卖！");
    }

    /**
     * 测试2：重复扣减测试
     * 同一订单ID扣减两次，第二次应该失败
     */
    @Test
    public void testDuplicateDeduct() {
        log.info("========== 开始重复扣减测试 ==========");

        Long orderId = 888888L;
        Long userId = 1001L;

        // 第一次扣减
        Long result1 = goodsStockService.deductStock(testGoodsId, orderId, userId, 1);
        log.info("第一次扣减结果: {}", result1);
        assert result1 >= 0 : "第一次扣减应该成功";

        // 第二次扣减（相同订单ID）
        Long result2 = goodsStockService.deductStock(testGoodsId, orderId, userId, 1);
        log.info("第二次扣减结果: {}", result2);
        assert result2 == -2 : "第二次扣减应该返回-2（重复扣减）";

        log.info("✅ 测试通过：重复扣减被正确拦截！");
    }

    /**
     * 测试3：库存回滚测试
     */
    @Test
    public void testRollbackStock() {
        log.info("========== 开始库存回滚测试 ==========");

        Long orderId = 777777L;
        Long userId = 1002L;

        // 1. 扣减库存
        Long result1 = goodsStockService.deductStock(testGoodsId, orderId, userId, 1);
        log.info("扣减后库存: {}", result1);
        int stockAfterDeduct = result1.intValue();

        // 2. 回滚库存
        Long result2 = goodsStockService.rollbackStock(testGoodsId, orderId, 1);
        log.info("回滚后库存: {}", result2);

        // 验证
        assert result2 == stockAfterDeduct + 1 : "回滚后库存应该+1";

        // 3. 再次回滚（应该失败，因为扣减记录已删除）
        Long result3 = goodsStockService.rollbackStock(testGoodsId, orderId, 1);
        log.info("再次回滚结果: {}", result3);
        assert result3 == -1 : "无扣减记录时回滚应该返回-1";

        log.info("✅ 测试通过：库存回滚功能正常！");
    }

    /**
     * 测试4：极端并发测试（100线程抢购5个库存）
     */
    @Test
    public void testExtremeConcurrency() throws InterruptedException {
        log.info("========== 开始极端并发测试 ==========");
        
        // 设置库存为5
        Integer extremeStock = 5;
        Integer extremeThreads = 100;
        
        goodsStockService.initStock(testGoodsId, extremeStock);
        
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(extremeThreads);
        
        AtomicInteger successCount = new AtomicInteger(0);
        
        ExecutorService executorService = Executors.newFixedThreadPool(extremeThreads);
        
        for (int i = 0; i < extremeThreads; i++) {
            final int threadIndex = i;
            final Long orderId = 2000000L + i;
            final Long userId = 2000L + i;
            
            executorService.submit(() -> {
                try {
                    startLatch.await();
                    
                    Long result = goodsStockService.deductStock(
                            testGoodsId, orderId, userId, 1
                    );
                    
                    if (result >= 0) {
                        successCount.incrementAndGet();
                        log.info("线程{}抢购成功", threadIndex);
                    }
                } catch (Exception e) {
                    log.error("线程{}异常", threadIndex, e);
                } finally {
                    endLatch.countDown();
                }
            });
        }
        
        startLatch.countDown();
        endLatch.await();
        executorService.shutdown();
        
        int finalStock = goodsStockService.getStock(testGoodsId);
        
        log.info("极端并发测试结果:");
        log.info("初始库存: {}", extremeStock);
        log.info("并发线程: {}", extremeThreads);
        log.info("成功次数: {}", successCount.get());
        log.info("最终库存: {}", finalStock);
        
        assert successCount.get() == extremeStock : "发生超卖！";
        assert finalStock == 0 : "库存不一致！";
        
        log.info("✅ 测试通过：极端并发下未发生超卖！");
    }
}
