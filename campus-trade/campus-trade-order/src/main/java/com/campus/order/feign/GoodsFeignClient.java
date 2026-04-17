package com.campus.order.feign;

import com.campus.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

import java.util.Map;

@FeignClient(name = "campus-trade-goods", path = "/goods")
public interface GoodsFeignClient {

    @GetMapping("/detail/{goodsId}")
    Result<Map<String, Object>> getGoodsDetail(@PathVariable("goodsId") Long goodsId);

    @PutMapping("/{goodsId}/sold")
    Result<Void> markSold(@PathVariable("goodsId") Long goodsId);
}
