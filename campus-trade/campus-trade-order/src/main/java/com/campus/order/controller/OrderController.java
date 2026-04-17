package com.campus.order.controller;

import com.campus.common.constant.CommonConstants;
import com.campus.common.result.PageResult;
import com.campus.common.result.Result;
import com.campus.order.dto.CreateOrderDTO;
import com.campus.order.service.OrderService;
import com.campus.order.vo.OrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "订单接口")
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "创建订单")
    @PostMapping("/create")
    public Result<String> createOrder(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @Valid @RequestBody CreateOrderDTO dto) {
        return Result.success(orderService.createOrder(userId, dto));
    }

    @Operation(summary = "支付订单（模拟）")
    @PutMapping("/{orderId}/pay")
    public Result<Void> payOrder(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @PathVariable Long orderId) {
        orderService.payOrder(userId, orderId);
        return Result.success();
    }

    @Operation(summary = "取消订单")
    @PutMapping("/{orderId}/cancel")
    public Result<Void> cancelOrder(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @PathVariable Long orderId) {
        orderService.cancelOrder(userId, orderId);
        return Result.success();
    }

    @Operation(summary = "卖家确认交易")
    @PutMapping("/{orderId}/confirm")
    public Result<Void> confirmOrder(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @PathVariable Long orderId) {
        orderService.confirmOrder(userId, orderId);
        return Result.success();
    }

    @Operation(summary = "买家确认收货（订单完成）")
    @PutMapping("/{orderId}/complete")
    public Result<Void> completeOrder(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @PathVariable Long orderId) {
        orderService.completeOrder(userId, orderId);
        return Result.success();
    }

    @Operation(summary = "我的购买订单")
    @GetMapping("/buyer/list")
    public Result<PageResult<OrderVO>> buyerOrders(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @RequestParam(name = "status", required = false) Integer status,
            @RequestParam(name = "page", defaultValue = "1") Integer page,
            @RequestParam(name = "size", defaultValue = "10") Integer size) {
        return Result.success(orderService.getBuyerOrders(userId, status, page, size));
    }

    @Operation(summary = "我的出售订单")
    @GetMapping("/seller/list")
    public Result<PageResult<OrderVO>> sellerOrders(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @RequestParam(name = "status", required = false) Integer status,
            @RequestParam(name = "page", defaultValue = "1") Integer page,
            @RequestParam(name = "size", defaultValue = "10") Integer size) {
        return Result.success(orderService.getSellerOrders(userId, status, page, size));
    }

    @Operation(summary = "订单详情")
    @GetMapping("/{orderId}")
    public Result<OrderVO> orderDetail(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @PathVariable Long orderId) {
        return Result.success(orderService.getOrderDetail(userId, orderId));
    }
}
