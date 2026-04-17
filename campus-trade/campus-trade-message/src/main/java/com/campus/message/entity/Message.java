package com.campus.message.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("tb_message")
public class Message implements Serializable {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 发送者ID */
    private Long senderId;

    /** 接收者ID */
    private Long receiverId;

    /** 关联商品ID（可选） */
    private Long goodsId;

    /** 消息内容 */
    private String content;

    /** 消息类型: TEXT/IMAGE/SYSTEM/ORDER */
    private String type;

    /** 是否已读: 0未读 1已读 */
    private Integer isRead;

    /** 会话ID（senderId和receiverId拼接，小ID在前） */
    private String sessionId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer deleted;
}
