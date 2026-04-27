package com.campus.search.controller;

import cn.hutool.json.JSONUtil;
import com.campus.common.result.Result;
import com.campus.search.entity.GoodsDoc;
import com.campus.search.feign.GoodsFeignClient;
import com.campus.search.service.GoodsSearchService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * ES数据管理控制器
 * 用于初始化和维护ES索引数据
 */
@Slf4j
@Api(tags = "ES数据管理")
@RestController
@RequestMapping("/api/search/admin")
public class SearchAdminController {

    @Resource
    private GoodsSearchService goodsSearchService;

    @Resource
    private GoodsFeignClient goodsFeignClient;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @ApiOperation("全量初始化商品数据到ES")
    @PostMapping("/init/all")
    public Result<String> initAllGoods() {
        try {
            // 通过Feign调用goods服务获取所有商品数据
            Result<List<Map<String, Object>>> result = goodsFeignClient.getAllGoods(1);
            
            if (result == null || result.getData() == null) {
                return Result.fail("获取商品数据失败");
            }

            List<Map<String, Object>> goodsList = result.getData();
            int successCount = 0;
            int failCount = 0;

            for (Map<String, Object> goodsMap : goodsList) {
                try {
                    GoodsDoc goodsDoc = convertToGoodsDoc(goodsMap);
                    goodsSearchService.addGoods(goodsDoc);
                    successCount++;
                } catch (Exception e) {
                    log.error("添加商品到ES失败: {}", goodsMap.get("id"), e);
                    failCount++;
                }
            }

            String message = String.format("初始化完成: 成功 %d 条，失败 %d 条", successCount, failCount);
            log.info(message);
            return Result.success(message);
            
        } catch (Exception e) {
            log.error("全量初始化失败", e);
            return Result.fail("全量初始化失败: " + e.getMessage());
        }
    }

    @ApiOperation("重建ES索引")
    @PostMapping("/rebuild")
    public Result<String> rebuildIndex() {
        // 实际使用时，应该
        // 1. 调用goods服务获取所有商品数据
        // 2. 清空ES索引
        // 3. 重新插入所有数据
        
        return Result.success("索引重建功能需要配合goods服务实现");
    }

    /**
     * 将Map转换为GoodsDoc
     */
    private GoodsDoc convertToGoodsDoc(Map<String, Object> map) {
        GoodsDoc doc = new GoodsDoc();
        
        doc.setId(parseLong(map.get("id")));
        doc.setUserId(parseLong(map.get("user_id")));
        doc.setCategoryId(parseLong(map.get("category_id")));
        doc.setTitle((String) map.get("title"));
        doc.setDescription((String) map.get("description"));
        doc.setPrice(parseBigDecimal(map.get("price")));
        doc.setOriginalPrice(parseBigDecimal(map.get("original_price")));
        doc.setImages((String) map.get("images"));
        doc.setCondition(parseInt(map.get("condition")));
        doc.setStatus(parseInt(map.get("status")));
        doc.setViewCount(parseInt(map.get("view_count")));
        doc.setLocation((String) map.get("location"));
        doc.setStock(parseInt(map.get("stock")));
        
        if (map.get("create_time") != null) {
            doc.setCreateTime(parseLocalDateTime(map.get("create_time")));
        }
        if (map.get("update_time") != null) {
            doc.setUpdateTime(parseLocalDateTime(map.get("update_time")));
        }
        
        return doc;
    }

    private Long parseLong(Object value) {
        if (value == null) return null;
        if (value instanceof Number) return ((Number) value).longValue();
        return Long.parseLong(value.toString());
    }

    private Integer parseInt(Object value) {
        if (value == null) return null;
        if (value instanceof Number) return ((Number) value).intValue();
        return Integer.parseInt(value.toString());
    }

    private BigDecimal parseBigDecimal(Object value) {
        if (value == null) return null;
        if (value instanceof BigDecimal) return (BigDecimal) value;
        return new BigDecimal(value.toString());
    }

    private LocalDateTime parseLocalDateTime(Object value) {
        if (value == null) return null;
        if (value instanceof LocalDateTime) return (LocalDateTime) value;
        return LocalDateTime.parse(value.toString(), FORMATTER);
    }
}
