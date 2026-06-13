package com.campus.goods.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("tb_goods_comment")
public class GoodsComment implements Serializable {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 关联商品ID */
    private Long goodsId;

    /** 评论者ID */
    private Long userId;

    /** 父评论ID（NULL=一级评论） */
    private Long parentId;

    /** 被回复的用户ID */
    private Long replyToUserId;

    /** 评论内容 */
    private String content;

    /** 点赞数 */
    private Integer likeCount;

    /** 回复数 */
    private Integer replyCount;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
