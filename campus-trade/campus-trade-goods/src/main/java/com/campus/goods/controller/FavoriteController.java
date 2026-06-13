package com.campus.goods.controller;

import com.campus.common.constant.CommonConstants;
import com.campus.common.result.PageResult;
import com.campus.common.result.Result;
import com.campus.goods.service.GoodsFavoriteService;
import com.campus.goods.vo.GoodsVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Api(tags = "商品收藏接口")
@RestController
@RequestMapping("/goods/favorite")
@RequiredArgsConstructor
public class FavoriteController {

    private final GoodsFavoriteService favoriteService;

    @ApiOperation("收藏商品")
    @PostMapping("/{goodsId}")
    public Result<Void> favorite(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @PathVariable Long goodsId) {
        favoriteService.favorite(userId, goodsId);
        return Result.success();
    }

    @ApiOperation("取消收藏")
    @DeleteMapping("/{goodsId}")
    public Result<Void> unfavorite(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @PathVariable Long goodsId) {
        favoriteService.unfavorite(userId, goodsId);
        return Result.success();
    }

    @ApiOperation("是否已收藏")
    @GetMapping("/{goodsId}/check")
    public Result<Boolean> isFavorite(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @PathVariable Long goodsId) {
        return Result.success(favoriteService.isFavorite(userId, goodsId));
    }

    @ApiOperation("我的收藏列表")
    @GetMapping("/my")
    public Result<PageResult<GoodsVO>> myFavorites(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @RequestParam(name = "page", defaultValue = "1") Integer page,
            @RequestParam(name = "size", defaultValue = "12") Integer size) {
        return Result.success(favoriteService.getMyFavorites(userId, page, size));
    }
}
