package com.campus.order.controller;

import com.campus.common.constant.CommonConstants;
import com.campus.common.result.Result;
import com.campus.order.service.SeckillService;
import com.campus.order.service.OutboxService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 秒杀接口 — 直连 Redis Lua，0.1ms 响应
 */
@Slf4j
@Api(tags = "秒杀接口")
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class SeckillController {

    private final SeckillService seckillService;
    private final OutboxService outboxService;

    @ApiOperation("秒杀抢购（直连Redis Lua，异步落库）")
    @PostMapping("/seckill")
    public Result<Map<String, Object>> seckill(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @RequestBody Map<String, Object> body) {

        Long goodsId = Long.valueOf(body.get("goodsId").toString());
        Long result = seckillService.trySeckill(userId, goodsId);

        if (result == -3L) return Result.fail("商品不存在");
        if (result == -2L) return Result.fail("您已抢过该商品");
        if (result == -1L) return Result.fail("已售罄");

        // Redis预扣成功 → 异步创建订单 → 立即返回
        Map<String, Object> outboxPayload = new HashMap<>();
        outboxPayload.put("userId", userId);
        outboxPayload.put("goodsId", goodsId);
        outboxPayload.put("quantity", 1);
        outboxPayload.put("remaining", result);
        // 写入本地消息表（与后续订单创建解耦）
        outboxService.savePending("SECKILL_" + userId + "_" + goodsId, "SECKILL_ORDER", outboxPayload);

        Map<String, Object> data = new HashMap<>();
        data.put("remaining", result);
        data.put("message", "抢购成功，订单处理中");
        log.info("[秒杀] 成功 userId={} goodsId={} 剩余={}", userId, goodsId, result);
        return Result.success(data);
    }

    @ApiOperation("释放秒杀预扣(取消时调用)")
    @DeleteMapping("/seckill/release")
    public Result<Long> releaseSeckill(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @RequestParam Long goodsId) {
        Long stock = seckillService.releaseSeckill(userId, goodsId);
        return Result.success(stock);
    }
}
