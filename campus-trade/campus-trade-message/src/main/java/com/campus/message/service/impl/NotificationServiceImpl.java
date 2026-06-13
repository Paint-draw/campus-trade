package com.campus.message.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.PageResult;
import com.campus.common.result.ResultCode;
import com.campus.message.entity.Notification;
import com.campus.message.mapper.NotificationMapper;
import com.campus.message.service.NotificationService;
import com.campus.message.service.WebSocketPushService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class NotificationServiceImpl extends ServiceImpl<NotificationMapper, Notification>
        implements NotificationService {

    private final WebSocketPushService pushService;

    public NotificationServiceImpl(WebSocketPushService pushService, NotificationMapper mapper) {
        this.pushService = pushService;
        this.baseMapper = mapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createAndPush(Notification notification) {
        notification.setIsRead(0);
        save(notification);
        if (pushService.isUserOnline(notification.getUserId())) {
            pushService.pushNotification(notification.getUserId(), notification);
        }
    }

    @Override
    public PageResult<Notification> getUserNotifications(Long userId, Integer page, Integer size) {
        Page<Notification> p = page(new Page<>(page, size),
                new LambdaQueryWrapper<Notification>()
                        .eq(Notification::getUserId, userId)
                        .orderByDesc(Notification::getCreateTime));
        return PageResult.of(p.getCurrent(), p.getSize(), p.getTotal(), p.getRecords());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markRead(Long userId, Long notificationId) {
        Notification notification = getById(notificationId);
        if (notification == null || !notification.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.NOTIFICATION_NOT_FOUND);
        }
        notification.setIsRead(1);
        updateById(notification);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAllRead(Long userId) {
        baseMapper.markAllRead(userId);
    }

    @Override
    public Integer getUnreadCount(Long userId) {
        return (int) count(new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .eq(Notification::getIsRead, 0));
    }
}
