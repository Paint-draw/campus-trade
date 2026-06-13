package com.campus.message.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.common.result.PageResult;
import com.campus.message.entity.Notification;

public interface NotificationService extends IService<Notification> {

    /** 创建通知并推送 */
    void createAndPush(Notification notification);

    /** 获取用户通知列表 */
    PageResult<Notification> getUserNotifications(Long userId, Integer page, Integer size);

    /** 标记单条通知已读 */
    void markRead(Long userId, Long notificationId);

    /** 标记全部已读 */
    void markAllRead(Long userId);

    /** 获取未读通知数 */
    Integer getUnreadCount(Long userId);
}
