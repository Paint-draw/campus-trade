package com.campus.message.controller;

import com.campus.common.constant.CommonConstants;
import com.campus.common.result.PageResult;
import com.campus.common.result.Result;
import com.campus.message.entity.Notification;
import com.campus.message.service.NotificationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Api(tags = "通知接口")
@RestController
@RequestMapping("/message/notification")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @ApiOperation("获取通知列表")
    @GetMapping("/list")
    public Result<PageResult<Notification>> list(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @RequestParam(name = "page", defaultValue = "1") Integer page,
            @RequestParam(name = "size", defaultValue = "20") Integer size) {
        return Result.success(notificationService.getUserNotifications(userId, page, size));
    }

    @ApiOperation("标记通知已读")
    @PutMapping("/{notificationId}/read")
    public Result<Void> markRead(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @PathVariable Long notificationId) {
        notificationService.markRead(userId, notificationId);
        return Result.success();
    }

    @ApiOperation("全部标记已读")
    @PutMapping("/read-all")
    public Result<Void> markAllRead(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId) {
        notificationService.markAllRead(userId);
        return Result.success();
    }

    @ApiOperation("获取未读通知数")
    @GetMapping("/unread")
    public Result<Integer> unread(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId) {
        return Result.success(notificationService.getUnreadCount(userId));
    }

    @ApiOperation("创建通知（内部调用）")
    @PostMapping("/internal/create")
    public Result<Void> createNotification(@RequestBody Notification notification) {
        notificationService.createAndPush(notification);
        return Result.success();
    }
}
