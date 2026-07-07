package com.campus.admin.controller;

import com.campus.admin.dto.FeaturedDTO;
import com.campus.admin.entity.FeaturedGoods;
import com.campus.admin.feign.GoodsFeignClient;
import com.campus.admin.feign.UserFeignClient;
import com.campus.admin.service.FeaturedGoodsService;
import com.campus.common.constant.CommonConstants;
import com.campus.common.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.*;

@Slf4j
@Api(tags = "精选商品管理")
@RestController
@RequestMapping("/admin/featured")
@RequiredArgsConstructor
public class FeaturedGoodsController {

    private final FeaturedGoodsService featuredGoodsService;
    private final GoodsFeignClient goodsFeignClient;
    private final UserFeignClient userFeignClient;

    private String getAdminName(Long id) {
        try { return String.valueOf(userFeignClient.getUserInfo(id).getData().getOrDefault("nickname", "")); }
        catch (Exception e) { log.warn("获取管理员昵称失败: adminId={}, error={}", id, e.getMessage()); return ""; }
    }

    @ApiOperation("精选列表（管理后台）")
    @GetMapping
    public Result<List<FeaturedGoods>> list() {
        return Result.success(featuredGoodsService.listActive());
    }

    @ApiOperation("添加精选")
    @PostMapping
    public Result<Void> add(@Valid @RequestBody FeaturedDTO dto,
                            @RequestHeader(CommonConstants.USER_ID_HEADER) Long adminId,
                            javax.servlet.http.HttpServletRequest request) {
        String name = getAdminName(adminId);
        featuredGoodsService.addFeatured(dto, adminId, name, request.getRemoteAddr());
        return Result.success();
    }

    @ApiOperation("移除精选（按精选记录ID）")
    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id,
                               @RequestHeader(CommonConstants.USER_ID_HEADER) Long adminId,
                               javax.servlet.http.HttpServletRequest request) {
        String name = getAdminName(adminId);
        featuredGoodsService.removeFeatured(id, adminId, name, request.getRemoteAddr());
        return Result.success();
    }

    @ApiOperation("取消精选（按商品ID）")
    @DeleteMapping("/by-goods/{goodsId}")
    public Result<Void> removeByGoodsId(@PathVariable Long goodsId,
                                        @RequestHeader(CommonConstants.USER_ID_HEADER) Long adminId,
                                        javax.servlet.http.HttpServletRequest request) {
        String name = getAdminName(adminId);
        featuredGoodsService.removeByGoodsId(goodsId, adminId, name, request.getRemoteAddr());
        return Result.success();
    }

    @ApiOperation("精选商品列表（公开，含商品详情）")
    @GetMapping("/public")
    public Result<List<Map<String, Object>>> publicFeatured() {
        List<FeaturedGoods> featured = featuredGoodsService.listActive();
        if (featured.isEmpty()) return Result.success(Collections.emptyList());

        List<Map<String, Object>> result = new ArrayList<>();
        for (FeaturedGoods fg : featured) {
            try {
                Map<String, Object> goods = goodsFeignClient.getGoodsDetail(fg.getGoodsId()).getData();
                if (goods != null && Integer.valueOf(1).equals(goods.get("status"))) {
                    goods.put("featuredPosition", fg.getPosition());
                    goods.put("featuredId", fg.getId());
                    result.add(goods);
                }
            } catch (Exception e) {
                log.debug("精选商品已下架或删除: goodsId={}", fg.getGoodsId());
            }
        }
        return Result.success(result);
    }
}
