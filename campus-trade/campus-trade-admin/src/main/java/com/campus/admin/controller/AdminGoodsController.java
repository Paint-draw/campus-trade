package com.campus.admin.controller;

import com.campus.admin.dto.FeaturedDTO;
import com.campus.admin.feign.GoodsFeignClient;
import com.campus.admin.feign.MessageFeignClient;
import com.campus.admin.service.FeaturedGoodsService;
import com.campus.common.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Api(tags = "管理员商品管理")
@RestController
@RequestMapping("/admin/goods")
@RequiredArgsConstructor
public class AdminGoodsController {

    private final GoodsFeignClient goodsFeignClient;
    private final MessageFeignClient messageFeignClient;
    private final FeaturedGoodsService featuredGoodsService;

    @ApiOperation("商品列表（支持搜索筛选）")
    @GetMapping("/list")
    public Result<Map<String, Object>> list(@RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) Long categoryId,
                                            @RequestParam(required = false) Double minPrice,
                                            @RequestParam(required = false) Double maxPrice,
                                            @RequestParam(defaultValue = "createTime") String sortField,
                                            @RequestParam(defaultValue = "1") Integer page,
                                            @RequestParam(defaultValue = "12") Integer size) {
        return goodsFeignClient.list(keyword, categoryId, minPrice, maxPrice, sortField, "desc", page, size);
    }

    @ApiOperation("商品详情")
    @GetMapping("/{goodsId}")
    public Result<Map<String, Object>> getDetail(@PathVariable Long goodsId) {
        return goodsFeignClient.getGoodsDetail(goodsId);
    }

    @ApiOperation("下架商品并通知卖家")
    @PutMapping("/{goodsId}/off")
    public Result<Void> offShelf(@PathVariable Long goodsId) {
        goodsFeignClient.adminOffShelf(goodsId);
        try {
            Map<String, Object> goods = goodsFeignClient.getGoodsDetail(goodsId).getData();
            if (goods != null && goods.get("userId") != null) {
                sendNotify(Long.valueOf(goods.get("userId").toString()), goodsId,
                        "商品下架通知", "您的商品「" + goods.get("title") + "」已被管理员下架。如有疑问请联系平台客服。", "ORDER");
            }
        } catch (Exception e) {
            log.warn("[商品管理] 通知卖家失败: goodsId={}, error={}", goodsId, e.getMessage());
        }
        return Result.success();
    }

    @ApiOperation("设为精选并通知卖家")
    @PutMapping("/{goodsId}/feature")
    public Result<Void> setFeatured(@PathVariable Long goodsId, @RequestBody FeaturedDTO dto) {
        dto.setGoodsId(goodsId);
        featuredGoodsService.addFeatured(dto);
        try {
            Map<String, Object> goods = goodsFeignClient.getGoodsDetail(goodsId).getData();
            if (goods != null && goods.get("userId") != null) {
                sendNotify(Long.valueOf(goods.get("userId").toString()), goodsId,
                        "商品入选精选", "恭喜！您的商品「" + goods.get("title") + "」已被管理员设为精选推荐，将获得更多曝光机会！", "SYSTEM");
            }
        } catch (Exception e) {
            log.warn("[商品管理] 通知卖家失败: goodsId={}, error={}", goodsId, e.getMessage());
        }
        return Result.success();
    }

    private void sendNotify(Long userId, Long goodsId, String title, String content, String type) {
        Map<String, Object> notif = new HashMap<>();
        notif.put("userId", userId);
        notif.put("type", type);
        notif.put("title", title);
        notif.put("content", content);
        notif.put("relatedId", goodsId);
        notif.put("isRead", 0);
        notif.put("createTime", LocalDateTime.now().toString());
        try {
            messageFeignClient.createNotification(notif);
            log.info("[通知] 已发送通知给userId={}: {}", userId, title);
        } catch (Exception e) {
            log.error("[通知] 发送失败: userId={}, error={}", userId, e.getMessage());
        }
    }
}
