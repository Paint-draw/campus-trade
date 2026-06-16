package com.campus.goods.controller;

import com.campus.common.constant.CommonConstants;
import com.campus.common.result.PageResult;
import com.campus.common.result.Result;
import com.campus.goods.dto.GoodsPublishDTO;
import com.campus.goods.dto.GoodsQueryDTO;
import com.campus.goods.dto.StockDeductMessage;
import com.campus.goods.service.GoodsService;
import com.campus.goods.service.GoodsStockService;
import com.campus.goods.service.OssService;
import com.campus.goods.vo.GoodsVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@Slf4j
@Api(tags = "商品接口")
@RestController
@RequestMapping("/goods")
@RequiredArgsConstructor
public class GoodsController {

    private final GoodsService goodsService;
    private final OssService ossService;
    private final GoodsStockService goodsStockService;

    @ApiOperation("发布商品")
    @PostMapping("/publish")
    public Result<Long> publish(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @Valid @RequestBody GoodsPublishDTO dto) {
        return Result.success(goodsService.publish(userId, dto));
    }

    @ApiOperation("商品详情")
    @GetMapping("/detail/{goodsId}")
    public Result<GoodsVO> detail(@PathVariable Long goodsId) {
        return Result.success(goodsService.getGoodsDetail(goodsId));
    }

    @ApiOperation("商品列表/搜索")
    @GetMapping("/list")
    public Result<PageResult<GoodsVO>> list(GoodsQueryDTO dto) {
        return Result.success(goodsService.queryGoods(dto));
    }

    @ApiOperation("我发布的商品")
    @GetMapping("/my")
    public Result<PageResult<GoodsVO>> myGoods(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @RequestParam(name = "status", required = false) Integer status,
            @RequestParam(name = "page", defaultValue = "1") Integer page,
            @RequestParam(name = "size", defaultValue = "10") Integer size) {
        log.info("[商品服务] 查询我的商品, userId={}, status={}, page={}, size={}", userId, status, page, size);
        return Result.success(goodsService.getMyGoods(userId, status, page, size));
    }

    @ApiOperation("修改商品")
    @PutMapping("/{goodsId}")
    public Result<Void> update(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @PathVariable Long goodsId,
            @Valid @RequestBody GoodsPublishDTO dto) {
        goodsService.updateGoods(userId, goodsId, dto);
        return Result.success();
    }

    @ApiOperation("下架商品")
    @PutMapping("/{goodsId}/off")
    public Result<Void> offShelf(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @PathVariable Long goodsId) {
        goodsService.offShelf(userId, goodsId);
        return Result.success();
    }

    @ApiOperation("管理员强制下架（内部调用）")
    @PutMapping("/{goodsId}/admin-off")
    public Result<Void> adminOffShelf(@PathVariable Long goodsId) {
        goodsService.adminOffShelf(goodsId);
        return Result.success();
    }

    @ApiOperation("上架商品")
    @PutMapping("/{goodsId}/on")
    public Result<Void> onShelf(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @PathVariable Long goodsId) {
        goodsService.onShelf(userId, goodsId);
        return Result.success();
    }

    @ApiOperation("标记商品为已售出（订单支付后调用）")
    @PutMapping("/{goodsId}/sold")
    public Result<Void> markSold(@PathVariable Long goodsId) {
        log.info("[商品服务] 标记商品为已售出, goodsId={}", goodsId);
        goodsService.markSold(goodsId);
        return Result.success();
    }

    @ApiOperation("上传商品图片")
    @PostMapping("/image/upload")
    public Result<String> uploadImage(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @RequestParam(name = "file") MultipartFile file) {
        return Result.success(ossService.upload(file));
    }

    @ApiOperation("检查商品库存")
    @GetMapping("/stock/{goodsId}")
    public Result<Integer> checkStock(@PathVariable Long goodsId) {
        return Result.success(goodsService.checkStock(goodsId));
    }

    @ApiOperation("预扣库存（同步 Redis Lua，结果即真实库存状态）")
    @PostMapping("/stock/deduct")
    public Result<Long> deductStock(@RequestBody StockDeductMessage message) {
        Long result = goodsStockService.deductStock(
                message.getGoodsId(), message.getOrderId(),
                message.getUserId(), message.getQuantity());
        if (result == null || result <= 0) return Result.fail("库存扣减失败");
        goodsStockService.syncStockToDb(message.getGoodsId());
        log.info("[库存] 预扣: goodsId={}, orderId={}, 剩余={}", message.getGoodsId(), message.getOrderId(), result);
        return Result.success(result);
    }

    @ApiOperation("释放库存（同步 Redis Lua，订单取消时调用）")
    @PostMapping("/stock/rollback")
    public Result<Long> rollbackStock(@RequestBody StockDeductMessage message) {
        Long result = goodsStockService.rollbackStock(
                message.getGoodsId(), message.getOrderId(), message.getQuantity());
        if (result == null || result <= 0) return Result.fail("库存释放失败");
        goodsStockService.syncStockToDb(message.getGoodsId());
        log.info("[库存] 释放: goodsId={}, orderId={}, 恢复后={}", message.getGoodsId(), message.getOrderId(), result);
        return Result.success(result);
    }

    @ApiOperation("获取所有商品（用于ES初始化）")
    @GetMapping("/all")
    public Result<List<Map<String, Object>>> getAllGoods(
            @RequestParam(name = "status", defaultValue = "1") Integer status) {
        return Result.success(goodsService.getAllGoodsForES(status));
    }

    @ApiOperation("商品总数（内部调用）")
    @GetMapping("/count")
    public Result<Long> count() {
        return Result.success(goodsService.count());
    }

    @ApiOperation("同步库存到数据库（内部调用）")
    @PutMapping("/{goodsId}/sync-stock")
    public Result<Void> syncStock(@PathVariable Long goodsId) {
        goodsStockService.syncStockToDb(goodsId);
        return Result.success();
    }
}
