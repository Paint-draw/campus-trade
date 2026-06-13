package com.campus.user.controller;

import com.campus.common.constant.CommonConstants;
import com.campus.common.result.PageResult;
import com.campus.common.result.Result;
import com.campus.user.service.UserFollowService;
import com.campus.user.vo.FollowVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Api(tags = "关注接口")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class FollowController {

    private final UserFollowService followService;

    @ApiOperation("关注用户")
    @PostMapping("/follow/{followeeId}")
    public Result<Void> follow(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @PathVariable Long followeeId) {
        followService.follow(userId, followeeId);
        return Result.success();
    }

    @ApiOperation("取消关注")
    @DeleteMapping("/follow/{followeeId}")
    public Result<Void> unfollow(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @PathVariable Long followeeId) {
        followService.unfollow(userId, followeeId);
        return Result.success();
    }

    @ApiOperation("检查是否已关注")
    @GetMapping("/follow/{followeeId}/check")
    public Result<Boolean> isFollowing(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @PathVariable Long followeeId) {
        return Result.success(followService.isFollowing(userId, followeeId));
    }

    @ApiOperation("我的关注列表")
    @GetMapping("/following")
    public Result<PageResult<FollowVO>> following(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @RequestParam(name = "page", defaultValue = "1") Integer page,
            @RequestParam(name = "size", defaultValue = "10") Integer size) {
        return Result.success(followService.getFollowingList(userId, page, size));
    }

    @ApiOperation("我的粉丝列表")
    @GetMapping("/followers")
    public Result<PageResult<FollowVO>> followers(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @RequestParam(name = "page", defaultValue = "1") Integer page,
            @RequestParam(name = "size", defaultValue = "10") Integer size) {
        return Result.success(followService.getFollowerList(userId, page, size));
    }

    @ApiOperation("获取某用户的关注数")
    @GetMapping("/{userId}/following-count")
    public Result<Long> followingCount(@PathVariable Long userId) {
        return Result.success(followService.getFollowingCount(userId));
    }

    @ApiOperation("获取某用户的粉丝数")
    @GetMapping("/{userId}/follower-count")
    public Result<Long> followerCount(@PathVariable Long userId) {
        return Result.success(followService.getFollowerCount(userId));
    }
}
