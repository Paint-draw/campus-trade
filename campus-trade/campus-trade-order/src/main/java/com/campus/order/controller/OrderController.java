package com.campus.order.controller;

import com.campus.common.constant.CommonConstants;
import com.campus.common.result.PageResult;
import com.campus.common.result.Result;
import com.campus.order.dto.CreateOrderDTO;
import com.campus.order.service.OrderService;
import com.campus.order.service.OutboxService;
import com.campus.order.service.SeckillService;
import com.campus.order.vo.OrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

/**
 * 所有订单统一走 Redis Lua 预扣库存 + Outbox 异步落库，防止高并发超卖
 */
@Slf4j
@Api(tags = "订单接口")
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final SeckillService seckillService;
    private final OutboxService outboxService;

    @ApiOperation("创建订单（Redis Lua预扣 + Outbox异步落库）")
    @PostMapping("/create")
    public Result<Map<String, Object>> createOrder(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @Valid @RequestBody CreateOrderDTO dto) {

        Long result = seckillService.trySeckill(userId, dto.getGoodsId());

        if (result == null) return Result.fail("系统繁忙，请重试");
        if (result == -3L) return Result.fail("商品不存在");
        if (result == -2L) return Result.fail("您已购买过该商品，请勿重复下单");
        if (result == -1L) return Result.fail("库存不足");

        // Redis 预扣成功 → 写 Outbox → 异步创建订单
        Map<String, Object> payload = new HashMap<>();
        payload.put("userId", userId);
        payload.put("goodsId", dto.getGoodsId());
        payload.put("remaining", result);
        String orderNo = "ORD_" + userId + "_" + dto.getGoodsId() + "_" + System.currentTimeMillis();
        try {
            outboxService.savePending(orderNo, "SECKILL_ORDER", payload);
        } catch (Exception e) {
            // Outbox写入失败 → 回滚Redis预扣，防止库存丢失
            seckillService.releaseSeckill(userId, dto.getGoodsId());
            log.error("[下单] Outbox 写入失败，已回滚库存: userId={}, goodsId={}", userId, dto.getGoodsId(), e);
            return Result.fail("下单失败，请重试");
        }

        Map<String, Object> data = new HashMap<>();
        data.put("remaining", result);
        data.put("message", "下单成功，订单处理中");
        log.info("[下单] userId={} goodsId={} 剩余库存={}", userId, dto.getGoodsId(), result);
        return Result.success(data);
    }

    @ApiOperation("支付订单（模拟）")
    @PutMapping("/{orderId}/pay")
    public Result<Void> payOrder(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @PathVariable Long orderId) {
        orderService.payOrder(userId, orderId);
        return Result.success();
    }

    @ApiOperation("取消订单并释放库存")
    @PutMapping("/{orderId}/cancel")
    public Result<Void> cancelOrder(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @PathVariable Long orderId) {
        orderService.cancelOrder(userId, orderId);
        return Result.success();
    }

    @ApiOperation("卖家确认订单")
    @PutMapping("/{orderId}/confirm")
    public Result<Void> confirmOrder(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @PathVariable Long orderId) {
        orderService.confirmOrder(userId, orderId);
        return Result.success();
    }

    @ApiOperation("买家确认收货（订单完成）")
    @PutMapping("/{orderId}/complete")
    public Result<Void> completeOrder(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @PathVariable Long orderId) {
        orderService.completeOrder(userId, orderId);
        return Result.success();
    }

    @ApiOperation("我的购买订单")
    @GetMapping("/buyer/list")
    public Result<PageResult<OrderVO>> buyerOrders(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @RequestParam(name = "status", required = false) Integer status,
            @RequestParam(name = "page", defaultValue = "1") Integer page,
            @RequestParam(name = "size", defaultValue = "10") Integer size) {
        return Result.success(orderService.getBuyerOrders(userId, status, page, size));
    }

    @ApiOperation("我的出售订单")
    @GetMapping("/seller/list")
    public Result<PageResult<OrderVO>> sellerOrders(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @RequestParam(name = "status", required = false) Integer status,
            @RequestParam(name = "page", defaultValue = "1") Integer page,
            @RequestParam(name = "size", defaultValue = "10") Integer size) {
        return Result.success(orderService.getSellerOrders(userId, status, page, size));
    }

    @ApiOperation("订单详情")
    @GetMapping("/{orderId}")
    public Result<OrderVO> orderDetail(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @PathVariable Long orderId) {
        return Result.success(orderService.getOrderDetail(userId, orderId));
    }

    @ApiOperation("订单总数（内部调用）")
    @GetMapping("/count")
    public Result<Long> count() {
        return Result.success(orderService.count());
    }
}
