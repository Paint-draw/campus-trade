package com.campus.search.feign;

import com.campus.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * 商品服务Feign客户�?
 */
@FeignClient(name = "campus-trade-goods", path = "/goods")
public interface GoodsFeignClient {

    /**
     * 获取所有商品（用于ES初始化）
     * 注意：需要在goods服务中添加这个接�?
     */
    @GetMapping("/all")
    Result<List<Map<String, Object>>> getAllGoods(@RequestParam(defaultValue = "1") Integer status);
}
