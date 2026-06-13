package com.campus.goods.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class CommentPublishDTO {

    @NotNull(message = "商品ID不能为空")
    private Long goodsId;

    @NotBlank(message = "评论内容不能为空")
    private String content;

    /** 父评论ID（回复评论时必填） */
    private Long parentId;

    /** 被回复的用户ID */
    private Long replyToUserId;
}
