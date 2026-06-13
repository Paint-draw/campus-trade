package com.campus.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("tb_user_notify_setting")
public class UserNotifySetting implements Serializable {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 关注通知开关 */
    private Integer followNotify;

    /** 评论通知开关 */
    private Integer commentNotify;

    /** 评论点赞通知开关 */
    private Integer commentLikeNotify;

    /** 订单通知开关 */
    private Integer orderNotify;

    /** 系统通知开关 */
    private Integer systemNotify;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
