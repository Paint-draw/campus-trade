package com.campus.order.controller;

import com.campus.common.constant.CommonConstants;
import com.campus.common.result.PageResult;
import com.campus.common.result.Result;
import com.campus.common.exception.BusinessException;
import com.campus.order.dto.CreateOrderDTO;
import com.campus.order.service.OrderService;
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
 * 所有订单统一走 Redis Lua 预扣库存 + 订单/Outbox 同事务落库，防止高并发超卖
 */
@Slf4j
@Api(tags = "订单接口")
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final SeckillService seckillService;

    @ApiOperation("创建订单（Redis Lua预扣 + 订单/Outbox同事务落库）")
    @PostMapping("/create")
    public Result<Map<String, Object>> createOrder(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @Valid @RequestBody CreateOrderDTO dto) {

        Long result = seckillService.trySeckill(userId, dto.getGoodsId());

        if (result == null) return Result.fail("系统繁忙，请重试");
        if (result == -3L) return Result.fail("商品不存在");
        if (result == -2L) return Result.fail("您已购买过该商品，请勿重复下单");
        if (result == -1L) return Result.fail("库存不足");

        // Redis 预扣成功 → 订单 + 待发消息同事务落库
        String orderNo;
        try {
            orderNo = orderService.createOrderFromReservation(userId, dto, result);
        } catch (BusinessException e) {
            releaseReservation(userId, dto.getGoodsId(), e.getMessage());
            return Result.fail(e.getMessage());
        } catch (Exception e) {
            releaseReservation(userId, dto.getGoodsId(), e.getMessage());
            log.error("[下单] 订单落库失败，已回滚库存: userId={}, goodsId={}", userId, dto.getGoodsId(), e);
            return Result.fail("下单失败，请重试");
        }

        Map<String, Object> data = new HashMap<>();
        data.put("orderNo", orderNo);
        data.put("remaining", result);
        data.put("message", "下单成功");
        log.info("[下单] userId={} goodsId={} orderNo={} 剩余库存={}", userId, dto.getGoodsId(), orderNo, result);
        return Result.success(data);
    }

    private void releaseReservation(Long userId, Long goodsId, String reason) {
        try {
            seckillService.releaseSeckill(userId, goodsId);
            log.warn("[下单] 已回滚 Redis 预扣: userId={}, goodsId={}, reason={}", userId, goodsId, reason);
        } catch (Exception e) {
            log.error("[下单] 回滚 Redis 预扣失败，需人工核对: userId={}, goodsId={}", userId, goodsId, e);
        }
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
