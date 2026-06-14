package com.campus.admin.feign;

import com.campus.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "campus-trade-message", path = "/message")
public interface MessageFeignClient {

    @PostMapping("/notification/internal/create")
    Result<Void> createNotification(@RequestBody Map<String, Object> notification);
}
