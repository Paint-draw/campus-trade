package com.campus.message.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("tb_notification")
public class Notification implements Serializable {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 接收通知的用户ID */
    private Long userId;

    /** 通知类型: FOLLOW/COMMENT/COMMENT_LIKE/COMMENT_REPLY/ORDER/SYSTEM */
    private String type;

    /** 通知标题 */
    private String title;

    /** 通知内容 */
    private String content;

    /** 关联业务ID（点击跳转用） */
    private Long relatedId;

    /** 是否已读: 0未读 1已读 */
    private Integer isRead;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer deleted;
}
