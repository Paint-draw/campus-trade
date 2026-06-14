package com.campus.admin.feign;

import com.campus.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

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
}
