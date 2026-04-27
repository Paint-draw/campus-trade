package com.campus.search.controller;

import com.campus.common.result.PageResult;
import com.campus.common.result.Result;
import com.campus.search.dto.GoodsSearchDTO;
import com.campus.search.entity.GoodsDoc;
import com.campus.search.service.GoodsSearchService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 商品搜索控制器
 */
@Api(tags = "商品搜索")
@RestController
@RequestMapping("/api/search")
public class GoodsSearchController {

    @Resource
    private GoodsSearchService goodsSearchService;

    @ApiOperation("搜索商品")
    @PostMapping("/goods")
    public Result<PageResult<GoodsDoc>> searchGoods(@Validated @RequestBody GoodsSearchDTO searchDTO) {
        PageResult<GoodsDoc> result = goodsSearchService.searchGoods(searchDTO);
        return Result.success(result);
    }

    @ApiOperation("根据ID获取商品")
    @GetMapping("/goods/{id}")
    public Result<GoodsDoc> getGoodsById(@PathVariable Long id) {
        GoodsDoc goodsDoc = goodsSearchService.getGoodsById(id);
        if (goodsDoc != null) {
            return Result.success(goodsDoc);
        }
        return Result.fail("商品不存在");
    }
}
