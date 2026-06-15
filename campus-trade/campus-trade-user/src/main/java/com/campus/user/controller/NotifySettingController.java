package com.campus.user.controller;

import com.campus.common.constant.CommonConstants;
import com.campus.common.result.Result;
import com.campus.user.entity.UserNotifySetting;
import com.campus.user.service.UserNotifySettingService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Api(tags = "通知设置接口")
@RestController
@RequestMapping("/user/notify")
@RequiredArgsConstructor
public class NotifySettingController {

    private final UserNotifySettingService notifySettingService;

    @ApiOperation("获取通知设置")
    @GetMapping("/setting")
    public Result<UserNotifySetting> getSetting(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId) {
        return Result.success(notifySettingService.getSetting(userId));
    }

    /** 内部 Feign 调用 */
    @GetMapping("/setting/{userId}")
    public Result<UserNotifySetting> getSettingByUserId(@PathVariable Long userId) {
        return Result.success(notifySettingService.getSetting(userId));
    }

    @ApiOperation("更新通知设置")
    @PutMapping("/setting")
    public Result<Void> updateSetting(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @RequestBody UserNotifySetting setting) {
        notifySettingService.updateSetting(userId, setting);
        return Result.success();
    }

    @ApiOperation("查询开启系统通知的用户ID（内部调用）")
    @GetMapping("/system-enabled")
    public Result<List<Long>> getSystemNotifyEnabled() {
        List<Long> ids = notifySettingService.list(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UserNotifySetting>()
                        .eq(UserNotifySetting::getSystemNotify, 1))
                .stream().map(UserNotifySetting::getUserId).collect(Collectors.toList());
        return Result.success(ids);
    }
}
