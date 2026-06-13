package com.campus.message.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.message.entity.Notification;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface NotificationMapper extends BaseMapper<Notification> {

    /** 标记所有未读通知为已读 */
    @Update("UPDATE tb_notification SET is_read = 1 WHERE user_id = #{userId} AND is_read = 0")
    void markAllRead(Long userId);
}
