package com.campus.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("tb_user_follow")
public class UserFollow implements Serializable {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 关注者ID（粉丝） */
    private Long followerId;

    /** 被关注者ID */
    private Long followeeId;

    /** 状态: 1已关注 0已取消 */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
