package com.campus.message.feign;

import com.campus.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "campus-trade-user", path = "/user/notify")
public interface UserNotifyFeignClient {

    @GetMapping("/setting/{userId}")
    Result<Map<String, Object>> getSetting(@PathVariable Long userId);
}
