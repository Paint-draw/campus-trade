package com.campus.goods.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("tb_comment_like")
public class CommentLike implements Serializable {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 评论ID */
    private Long commentId;

    /** 点赞用户ID */
    private Long userId;

    /** 状态: 1已点赞 0已取消 */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
