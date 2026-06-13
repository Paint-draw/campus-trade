package com.campus.goods.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CommentVO {

    private Long id;
    private Long goodsId;
    private Long userId;
    private String nickname;
    private String avatar;
    private String content;
    private Integer likeCount;
    private Integer replyCount;
    private Boolean isLiked;
    private Long replyToUserId;
    private String replyToNickname;
    private LocalDateTime createTime;
    /** 子回复列表 */
    private List<CommentVO> replies;
}
