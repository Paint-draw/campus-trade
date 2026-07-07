package com.campus.admin.feign;

import com.campus.common.result.PageResult;
import com.campus.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(name = "campus-trade-user", path = "/user")
public interface UserFeignClient {

    @GetMapping("/count")
    Result<Long> count();

    @GetMapping("/list-all")
    Result<PageResult<Map<String, Object>>> listAll(@RequestParam(required = false) String keyword,
                                                     @RequestParam("page") Integer page,
                                                     @RequestParam("size") Integer size);

    @GetMapping("/info/{userId}")
    Result<Map<String, Object>> getUserInfo(@PathVariable("userId") Long userId);

    @GetMapping("/notify/system-enabled")
    Result<List<Long>> getSystemNotifyEnabledUsers();
}
