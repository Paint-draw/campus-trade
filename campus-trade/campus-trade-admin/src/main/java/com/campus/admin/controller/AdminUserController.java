package com.campus.admin.controller;

import com.campus.admin.feign.UserFeignClient;
import com.campus.common.result.PageResult;
import com.campus.common.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Api(tags = "管理员用户管理")
@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserFeignClient userFeignClient;

    @ApiOperation("用户列表（支持关键词搜索和分页）")
    @GetMapping
    public Result<PageResult<Map<String, Object>>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return userFeignClient.listAll(keyword, page, size);
    }

    @ApiOperation("用户详情")
    @GetMapping("/{userId}")
    public Result<Map<String, Object>> getInfo(@PathVariable Long userId) {
        return userFeignClient.getUserInfo(userId);
    }
}
