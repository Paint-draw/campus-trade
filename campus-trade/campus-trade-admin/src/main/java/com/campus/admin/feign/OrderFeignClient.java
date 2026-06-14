package com.campus.admin.feign;

import com.campus.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "campus-trade-order", path = "/order")
public interface OrderFeignClient {

    @GetMapping("/count")
    Result<Long> count();
}
