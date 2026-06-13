package com.campus.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.common.constant.CommonConstants;
import com.campus.user.entity.UserNotifySetting;
import com.campus.user.mapper.UserNotifySettingMapper;
import com.campus.user.service.UserNotifySettingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserNotifySettingServiceImpl extends ServiceImpl<UserNotifySettingMapper, UserNotifySetting>
        implements UserNotifySettingService {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public UserNotifySetting getSetting(Long userId) {
        UserNotifySetting setting = getOne(new LambdaQueryWrapper<UserNotifySetting>()
                .eq(UserNotifySetting::getUserId, userId));
        if (setting == null) {
            setting = new UserNotifySetting();
            setting.setUserId(userId);
            setting.setFollowNotify(1);
            setting.setCommentNotify(1);
            setting.setCommentLikeNotify(1);
            setting.setOrderNotify(1);
            setting.setSystemNotify(1);
            save(setting);
        }
        cacheSetting(setting);
        return setting;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSetting(Long userId, UserNotifySetting setting) {
        UserNotifySetting exist = getOne(new LambdaQueryWrapper<UserNotifySetting>()
                .eq(UserNotifySetting::getUserId, userId));
        if (exist == null) {
            setting.setUserId(userId);
            save(setting);
        } else {
            setting.setId(exist.getId());
            updateById(setting);
        }
        cacheSetting(setting);
    }

    /** 写 Redis 缓存，供 Message 服务查询 */
    private void cacheSetting(UserNotifySetting s) {
        try {
            Map<String, Object> map = Map.of(
                    "followNotify", s.getFollowNotify(),
                    "commentNotify", s.getCommentNotify(),
                    "commentLikeNotify", s.getCommentLikeNotify(),
                    "orderNotify", s.getOrderNotify(),
                    "systemNotify", s.getSystemNotify()
            );
            redisTemplate.opsForValue().set(
                    CommonConstants.NOTIFY_SETTING_KEY + s.getUserId(),
                    objectMapper.writeValueAsString(map));
        } catch (Exception e) {
            log.warn("缓存通知设置失败: userId={}", s.getUserId());
        }
    }
}
