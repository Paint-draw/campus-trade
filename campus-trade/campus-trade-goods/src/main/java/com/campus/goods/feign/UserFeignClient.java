package com.campus.goods.feign;

import com.campus.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

@FeignClient(name = "campus-trade-user", path = "/user")
public interface UserFeignClient {

    @GetMapping("/info/{userId}")
    Result<Map<String, Object>> getUserInfo(@PathVariable("userId") Long userId);

    /** 批量获取用户简要信息，避免 N+1 */
    @PostMapping("/batch-info")
    Result<Map<Long, Map<String, Object>>> batchGetUserInfo(@RequestBody List<Long> userIds);
}
