package com.campus.user.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.common.constant.CommonConstants;
import com.campus.common.result.PageResult;
import com.campus.common.result.Result;
import com.campus.user.dto.LoginDTO;
import com.campus.user.dto.RegisterDTO;
import com.campus.user.dto.UpdateUserDTO;
import com.campus.user.entity.User;
import com.campus.user.service.UserService;
import com.campus.user.vo.LoginVO;
import com.campus.user.vo.UserVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.stream.Collectors;

@Api(tags = "用户接口")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @ApiOperation("用户注册")
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO dto) {
        userService.register(dto);
        return Result.success();
    }

    @ApiOperation("用户登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success(userService.login(dto));
    }

    @ApiOperation("获取当前用户信息")
    @GetMapping("/info")
    public Result<UserVO> getUserInfo(@RequestHeader(CommonConstants.USER_ID_HEADER) Long userId) {
        return Result.success(userService.getUserInfo(userId));
    }

    @ApiOperation("根据ID获取用户信息（内部调用）")
    @GetMapping("/info/{userId}")
    public Result<UserVO> getUserInfoById(@PathVariable Long userId) {
        return Result.success(userService.getUserInfo(userId));
    }

    @ApiOperation("更新个人信息")
    @PutMapping("/info")
    public Result<Void> updateUserInfo(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @RequestBody UpdateUserDTO dto) {
        userService.updateUserInfo(userId, dto);
        return Result.success();
    }

    @ApiOperation("修改密码")
    @PutMapping("/password")
    public Result<Void> updatePassword(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @RequestBody Map<String, String> body) {
        userService.updatePassword(userId, body.get("oldPassword"), body.get("newPassword"));
        return Result.success();
    }

    @ApiOperation("上传头像")
    @PostMapping("/avatar/upload")
    public Result<String> uploadAvatar(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @RequestParam("file") MultipartFile file) {
        return Result.success(userService.uploadAvatar(userId, file));
    }

    @ApiOperation("用户总数（内部调用）")
    @GetMapping("/count")
    public Result<Long> count() {
        return Result.success(userService.count());
    }

    @ApiOperation("用户列表（内部调用，支持关键词搜索和分页）")
    @GetMapping("/list-all")
    public Result<PageResult<UserVO>> listAll(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                           .or().like(User::getNickname, keyword));
        }
        IPage<User> pg = userService.page(new Page<>(page, size), wrapper);
        java.util.List<UserVO> records = pg.getRecords().stream()
                .map(u -> userService.getUserInfo(u.getId()))
                .collect(Collectors.toList());
        return Result.success(PageResult.of(pg.getCurrent(), pg.getSize(), pg.getTotal(), records));
    }

    @ApiOperation("批量获取用户简要信息（内部Feign调用，避免N+1）")
    @PostMapping("/batch-info")
    public Result<java.util.Map<Long, java.util.Map<String, Object>>> batchInfo(
            @RequestBody java.util.List<Long> userIds) {
        java.util.Map<Long, java.util.Map<String, Object>> result = new java.util.LinkedHashMap<>();
        java.util.List<com.campus.user.entity.User> users = userService.listByIds(userIds);
        for (com.campus.user.entity.User u : users) {
            java.util.Map<String, Object> info = new java.util.HashMap<>();
            info.put("nickname", u.getNickname());
            info.put("avatar", u.getAvatar());
            info.put("school", u.getSchool());
            info.put("phone", u.getPhone());
            result.put(u.getId(), info);
        }
        return Result.success(result);
    }
}
