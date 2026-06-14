package com.campus.admin.controller;

import com.campus.admin.dto.FeaturedDTO;
import com.campus.admin.entity.FeaturedGoods;
import com.campus.admin.service.FeaturedGoodsService;
import com.campus.common.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Api(tags = "精选商品管理")
@RestController
@RequestMapping("/admin/featured")
@RequiredArgsConstructor
public class FeaturedGoodsController {

    private final FeaturedGoodsService featuredGoodsService;

    @ApiOperation("精选列表")
    @GetMapping
    public Result<List<FeaturedGoods>> list() {
        return Result.success(featuredGoodsService.listActive());
    }

    @ApiOperation("添加精选")
    @PostMapping
    public Result<Void> add(@Valid @RequestBody FeaturedDTO dto) {
        featuredGoodsService.addFeatured(dto);
        return Result.success();
    }

    @ApiOperation("移除精选")
    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        featuredGoodsService.removeFeatured(id);
        return Result.success();
    }
}
