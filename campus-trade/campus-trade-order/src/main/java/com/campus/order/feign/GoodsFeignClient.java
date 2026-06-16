package com.campus.order.feign;

import com.campus.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "campus-trade-goods", path = "/goods")
public interface GoodsFeignClient {

    @GetMapping("/detail/{goodsId}")
    Result<Map<String, Object>> getGoodsDetail(@PathVariable("goodsId") Long goodsId);

    @PutMapping("/{goodsId}/sold")
    Result<Void> markSold(@PathVariable("goodsId") Long goodsId);

    @GetMapping("/stock/{goodsId}")
    Result<Integer> checkStock(@PathVariable("goodsId") Long goodsId);

    @PostMapping("/stock/deduct")
    Result<Long> deductStock(@RequestBody Object message);

    @PostMapping("/stock/rollback")
    Result<Long> rollbackStock(@RequestBody Object message);

    @PutMapping("/{goodsId}/admin-off")
    Result<Void> offShelf(@PathVariable("goodsId") Long goodsId);

    @PutMapping("/{goodsId}/sync-stock")
    Result<Void> syncStock(@PathVariable("goodsId") Long goodsId);
}
