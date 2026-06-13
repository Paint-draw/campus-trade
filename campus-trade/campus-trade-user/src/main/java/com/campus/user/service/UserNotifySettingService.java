package com.campus.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.user.entity.UserNotifySetting;

public interface UserNotifySettingService extends IService<UserNotifySetting> {

    /** 获取用户通知设置 */
    UserNotifySetting getSetting(Long userId);

    /** 更新用户通知设置 */
    void updateSetting(Long userId, UserNotifySetting setting);
}
