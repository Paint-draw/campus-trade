package com.campus.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.aliyun.oss.OSS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.ResultCode;
import com.campus.common.utils.JwtUtil;
import com.campus.user.dto.LoginDTO;
import com.campus.user.dto.RegisterDTO;
import com.campus.user.dto.UpdateUserDTO;
import com.campus.user.entity.User;
import com.campus.user.mapper.UserMapper;
import com.campus.user.service.UserService;
import com.campus.user.vo.LoginVO;
import com.campus.user.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final StringRedisTemplate redisTemplate;
    private final OSS ossClient;
    private final com.campus.user.service.UserNotifySettingService notifySettingService;

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration}")
    private Long jwtExpiration;

    @Value("${aliyun.oss.bucket-name}")
    private String bucketName;

    @Value("${aliyun.oss.url-prefix}")
    private String urlPrefix;

    private static final String TOKEN_KEY_PREFIX = "user:token:";
    private static final long AVATAR_MAX_SIZE = 100 * 1024 * 1024L; // 100MB
    private static final String[] ALLOWED_TYPES = {"image/jpeg", "image/png", "image/gif", "image/webp"};

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterDTO dto) {
        long count = count(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new BusinessException(ResultCode.USER_ALREADY_EXISTS);
        }
        if (dto.getPhone() != null && !dto.getPhone().isBlank()) {
            long phoneCount = count(new LambdaQueryWrapper<User>()
                    .eq(User::getPhone, dto.getPhone()));
            if (phoneCount > 0) {
                throw new BusinessException(ResultCode.USER_ALREADY_EXISTS);
            }
        }
        User user = new User();
        BeanUtil.copyProperties(dto, user);
        user.setPassword(BCrypt.hashpw(dto.getPassword()));
        user.setRole("USER");
        user.setStatus(1);
        save(user);

        // 初始化通知设置（全部开启）
        try {
            com.campus.user.entity.UserNotifySetting setting = new com.campus.user.entity.UserNotifySetting();
            setting.setUserId(user.getId());
            setting.setFollowNotify(1);
            setting.setCommentNotify(1);
            setting.setCommentLikeNotify(1);
            setting.setOrderNotify(1);
            setting.setSystemNotify(1);
            notifySettingService.save(setting);
        } catch (Exception e) {
            log.warn("初始化通知设置失败: {}", e.getMessage());
        }

        log.info("用户注册成功: {}", dto.getUsername());
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        User user = getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        if (user.getStatus() == 0) {
            throw new BusinessException(ResultCode.USER_DISABLED);
        }
        if (!BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.USER_PASSWORD_ERROR);
        }
        String token = JwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole(), jwtSecret);
        redisTemplate.opsForValue().set(
                TOKEN_KEY_PREFIX + user.getId(), token, jwtExpiration, TimeUnit.MILLISECONDS);

        LoginVO vo = new LoginVO();
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setPhone(user.getPhone());
        vo.setSchool(user.getSchool());
        vo.setRole(user.getRole());
        vo.setToken(token);
        return vo;
    }

    @Override
    public UserVO getUserInfo(Long userId) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        UserVO vo = new UserVO();
        BeanUtil.copyProperties(user, vo);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserInfo(Long userId, UpdateUserDTO dto) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        BeanUtil.copyProperties(dto, user, true);
        updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePassword(Long userId, String oldPassword, String newPassword) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        if (!BCrypt.checkpw(oldPassword, user.getPassword())) {
            throw new BusinessException(ResultCode.USER_PASSWORD_ERROR);
        }
        user.setPassword(BCrypt.hashpw(newPassword));
        updateById(user);
        redisTemplate.delete(TOKEN_KEY_PREFIX + userId);
    }

    @Override
    public String uploadAvatar(Long userId, MultipartFile file) {
        // 验证用户存在
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        // 校验文件
        if (file.isEmpty()) {
            throw new BusinessException(ResultCode.FILE_UPLOAD_FAIL);
        }
        if (file.getSize() > AVATAR_MAX_SIZE) {
            throw new BusinessException(400, "头像大小不能超过100MB");
        }
        String contentType = file.getContentType();
        boolean typeOk = false;
        for (String type : ALLOWED_TYPES) {
            if (type.equals(contentType)) {
                typeOk = true;
                break;
            }
        }
        if (!typeOk) {
            throw new BusinessException(ResultCode.FILE_TYPE_NOT_SUPPORT);
        }

        // 生成唯一文件名
        String originalName = file.getOriginalFilename();
        String suffix = originalName != null && originalName.contains(".")
                ? originalName.substring(originalName.lastIndexOf(".")) : ".jpg";
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String objectName = "user/avatars/" + date + "/" + userId + "_" + UUID.randomUUID() + suffix;

        try {
            // 上传到OSS
            ossClient.putObject(bucketName, objectName, file.getInputStream());
            String url = urlPrefix + objectName;
            log.debug("头像上传成功, userId: {}, url: {}", userId, url);

            // 更新用户头像URL
            user.setAvatar(url);
            updateById(user);

            return url;
        } catch (IOException e) {
            log.error("头像上传失败, userId: {}", userId, e);
            throw new BusinessException(ResultCode.FILE_UPLOAD_FAIL);
        }
    }
}
