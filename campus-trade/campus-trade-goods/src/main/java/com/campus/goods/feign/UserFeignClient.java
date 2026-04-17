package com.campus.goods.feign;

import com.campus.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "campus-trade-user", path = "/user")
public interface UserFeignClient {

    @GetMapping("/info/{userId}")
    Result<Map<String, Object>> getUserInfo(@PathVariable("userId") Long userId);
}
