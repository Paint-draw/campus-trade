package com.campus.user.controller;

import com.campus.common.constant.CommonConstants;
import com.campus.common.result.Result;
import com.campus.user.dto.LoginDTO;
import com.campus.user.dto.RegisterDTO;
import com.campus.user.dto.UpdateUserDTO;
import com.campus.user.service.UserService;
import com.campus.user.vo.LoginVO;
import com.campus.user.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Tag(name = "用户接口")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO dto) {
        userService.register(dto);
        return Result.success();
    }

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success(userService.login(dto));
    }

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/info")
    public Result<UserVO> getUserInfo(@RequestHeader(CommonConstants.USER_ID_HEADER) Long userId) {
        return Result.success(userService.getUserInfo(userId));
    }

    @Operation(summary = "根据ID获取用户信息（内部调用）")
    @GetMapping("/info/{userId}")
    public Result<UserVO> getUserInfoById(@PathVariable Long userId) {
        return Result.success(userService.getUserInfo(userId));
    }

    @Operation(summary = "更新个人信息")
    @PutMapping("/info")
    public Result<Void> updateUserInfo(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @RequestBody UpdateUserDTO dto) {
        userService.updateUserInfo(userId, dto);
        return Result.success();
    }

    @Operation(summary = "修改密码")
    @PutMapping("/password")
    public Result<Void> updatePassword(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @RequestBody Map<String, String> body) {
        userService.updatePassword(userId, body.get("oldPassword"), body.get("newPassword"));
        return Result.success();
    }

    @Operation(summary = "上传头像")
    @PostMapping("/avatar/upload")
    public Result<String> uploadAvatar(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @RequestParam("file") MultipartFile file) {
        return Result.success(userService.uploadAvatar(userId, file));
    }
}
