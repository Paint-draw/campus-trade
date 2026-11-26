package com.campus.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.common.constant.CommonConstants;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.PageResult;
import com.campus.common.result.ResultCode;
import com.campus.user.entity.User;
import com.campus.user.entity.UserFollow;
import com.campus.user.mapper.UserFollowMapper;
import com.campus.user.service.UserFollowService;
import com.campus.user.service.UserService;
import com.campus.user.vo.FollowVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserFollowServiceImpl extends ServiceImpl<UserFollowMapper, UserFollow> implements UserFollowService {

    private final UserService userService;
    private final RedisTemplate<String, Object> redisTemplate;
    private final RabbitTemplate rabbitTemplate;
    private final com.campus.user.service.UserNotifySettingService notifySettingService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void follow(Long followerId, Long followeeId) {
        if (followerId.equals(followeeId)) {
            throw new BusinessException(ResultCode.FOLLOW_SELF);
        }
        // 检查目标用户是否存在
        User followee = userService.getById(followeeId);
        if (followee == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        UserFollow exist = getOne(new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowerId, followerId)
                .eq(UserFollow::getFolloweeId, followeeId));
        if (exist != null && exist.getStatus() == 1) {
            throw new BusinessException(ResultCode.FOLLOW_ALREADY);
        }

        if (exist != null) {
            exist.setStatus(1);
            updateById(exist);
        } else {
            UserFollow follow = new UserFollow();
            follow.setFollowerId(followerId);
            follow.setFolloweeId(followeeId);
            follow.setStatus(1);
            save(follow);
        }

        // 更新Redis缓存
        updateRedisFollowCache(followerId, followeeId, true);

        // 发送关注通知MQ（带上接收者的通知偏好）
        try {
            boolean skipPush = false;
            try {
                var setting = notifySettingService.getSetting(followeeId);
                skipPush = setting.getFollowNotify() != null && setting.getFollowNotify() == 0;
            } catch (Exception ignored) {}

            User follower = userService.getById(followerId);
            String nickname = follower != null ? follower.getNickname() : "用户";
            Map<String, Object> msg = new HashMap<>();
            msg.put("userId", followeeId);
            msg.put("type", "FOLLOW");
            msg.put("title", "新的关注");
            msg.put("content", nickname + " 关注了你");
            msg.put("relatedId", followerId);
            msg.put("skipPush", skipPush);
            rabbitTemplate.convertAndSend(CommonConstants.NOTIFICATION_EXCHANGE, CommonConstants.NOTIFICATION_KEY, msg);
        } catch (Exception e) {
            log.error("发送关注通知MQ失败: followerId={}, followeeId={}", followerId, followeeId, e);
        }

        log.debug("关注成功: {} -> {}", followerId, followeeId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unfollow(Long followerId, Long followeeId) {
        UserFollow exist = getOne(new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowerId, followerId)
                .eq(UserFollow::getFolloweeId, followeeId));
        if (exist == null || exist.getStatus() == 0) {
            throw new BusinessException(ResultCode.FOLLOW_NOT_EXIST);
        }
        exist.setStatus(0);
        updateById(exist);

        // 更新Redis缓存
        updateRedisFollowCache(followerId, followeeId, false);
        log.debug("取消关注: {} -> {}", followerId, followeeId);
    }

    @Override
    public Boolean isFollowing(Long followerId, Long followeeId) {
        if (followerId.equals(followeeId)) return false;
        // 先查Redis
        String followKey = CommonConstants.USER_FOLLOWING_KEY + followerId;
        Boolean cached = redisTemplate.opsForSet().isMember(followKey, followeeId.toString());
        if (Boolean.TRUE.equals(cached) && redisTemplate.opsForSet().size(followKey) > 0) {
            return true;
        }
        // 回源MySQL
        long count = count(new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowerId, followerId)
                .eq(UserFollow::getFolloweeId, followeeId)
                .eq(UserFollow::getStatus, 1));
        return count > 0;
    }

    @Override
    public PageResult<FollowVO> getFollowingList(Long userId, Integer page, Integer size) {
        Page<UserFollow> p = page(new Page<>(page, size),
                new LambdaQueryWrapper<UserFollow>()
                        .eq(UserFollow::getFollowerId, userId)
                        .eq(UserFollow::getStatus, 1)
                        .orderByDesc(UserFollow::getCreateTime));

        List<FollowVO> records = p.getRecords().stream().map(f -> {
            FollowVO vo = new FollowVO();
            vo.setFollowTime(f.getCreateTime());
            User u = userService.getById(f.getFolloweeId());
            if (u != null) {
                vo.setUserId(u.getId());
                vo.setNickname(u.getNickname());
                vo.setAvatar(u.getAvatar());
                vo.setSchool(u.getSchool());
            }
            return vo;
        }).collect(Collectors.toList());

        return PageResult.of(p.getCurrent(), p.getSize(), p.getTotal(), records);
    }

    @Override
    public PageResult<FollowVO> getFollowerList(Long userId, Integer page, Integer size) {
        Page<UserFollow> p = page(new Page<>(page, size),
                new LambdaQueryWrapper<UserFollow>()
                        .eq(UserFollow::getFolloweeId, userId)
                        .eq(UserFollow::getStatus, 1)
                        .orderByDesc(UserFollow::getCreateTime));

        List<FollowVO> records = p.getRecords().stream().map(f -> {
            FollowVO vo = new FollowVO();
            vo.setFollowTime(f.getCreateTime());
            User u = userService.getById(f.getFollowerId());
            if (u != null) {
                vo.setUserId(u.getId());
                vo.setNickname(u.getNickname());
                vo.setAvatar(u.getAvatar());
                vo.setSchool(u.getSchool());
            }
            return vo;
        }).collect(Collectors.toList());

        return PageResult.of(p.getCurrent(), p.getSize(), p.getTotal(), records);
    }

    @Override
    public Long getFollowingCount(Long userId) {
        // 先查Redis
        String key = CommonConstants.USER_FOLLOW_COUNT_KEY + userId + ":following";
        Object cached = redisTemplate.opsForValue().get(key);
        if (cached != null) {
            return Long.valueOf(cached.toString());
        }
        long count = count(new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowerId, userId)
                .eq(UserFollow::getStatus, 1));
        redisTemplate.opsForValue().set(key, count);
        return count;
    }

    @Override
    public Long getFollowerCount(Long userId) {
        String key = CommonConstants.USER_FOLLOW_COUNT_KEY + userId + ":follower";
        Object cached = redisTemplate.opsForValue().get(key);
        if (cached != null) {
            return Long.valueOf(cached.toString());
        }
        long count = count(new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFolloweeId, userId)
                .eq(UserFollow::getStatus, 1));
        redisTemplate.opsForValue().set(key, count);
        return count;
    }

    private void updateRedisFollowCache(Long followerId, Long followeeId, boolean isFollow) {
        String followingKey = CommonConstants.USER_FOLLOWING_KEY + followerId;
        String followerKey = CommonConstants.USER_FOLLOWER_KEY + followeeId;
        if (isFollow) {
            redisTemplate.opsForSet().add(followingKey, followeeId.toString());
            redisTemplate.opsForSet().add(followerKey, followerId.toString());
        } else {
            redisTemplate.opsForSet().remove(followingKey, followeeId.toString());
            redisTemplate.opsForSet().remove(followerKey, followerId.toString());
        }
        // 清除计数缓存
        redisTemplate.delete(CommonConstants.USER_FOLLOW_COUNT_KEY + followerId + ":following");
        redisTemplate.delete(CommonConstants.USER_FOLLOW_COUNT_KEY + followeeId + ":follower");
    }
}
