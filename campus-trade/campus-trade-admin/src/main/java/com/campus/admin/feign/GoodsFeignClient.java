package com.campus.admin.feign;

import com.campus.common.constant.CommonConstants;
import com.campus.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(name = "campus-trade-goods", path = "/goods")
public interface GoodsFeignClient {

    @GetMapping("/count")
    Result<Long> count();

    @GetMapping("/list")
    Result<Map<String, Object>> list(@RequestParam(required = false) String keyword,
                                     @RequestParam(required = false) Long categoryId,
                                     @RequestParam(required = false) Double minPrice,
                                     @RequestParam(required = false) Double maxPrice,
                                     @RequestParam(defaultValue = "createTime") String sortField,
                                     @RequestParam(defaultValue = "desc") String sortOrder,
                                     @RequestParam(defaultValue = "1") Integer page,
                                     @RequestParam(defaultValue = "12") Integer size);

    @GetMapping("/detail/{goodsId}")
    Result<Map<String, Object>> getGoodsDetail(@PathVariable("goodsId") Long goodsId);

    @PutMapping("/{goodsId}/admin-off")
    Result<Void> adminOffShelf(@PathVariable("goodsId") Long goodsId);

    @PutMapping("/{goodsId}/sync-stock")
    Result<Void> syncStock(@PathVariable("goodsId") Long goodsId);

    @DeleteMapping("/comment/{commentId}")
    Result<Void> deleteComment(@PathVariable("commentId") Long commentId,
                               @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId);

    @GetMapping("/comment/{commentId}/user-id")
    Result<Long> getCommentUserId(@PathVariable("commentId") Long commentId);
}
