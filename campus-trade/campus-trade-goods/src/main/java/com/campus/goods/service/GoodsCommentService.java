package com.campus.goods.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.common.result.PageResult;
import com.campus.goods.dto.CommentPublishDTO;
import com.campus.goods.entity.GoodsComment;
import com.campus.goods.vo.CommentVO;

public interface GoodsCommentService extends IService<GoodsComment> {

    /** 发表评论/回复 */
    Long publishComment(Long userId, CommentPublishDTO dto);

    /** 获取商品评论列表（一级评论+子回复） */
    PageResult<CommentVO> getComments(Long goodsId, Integer page, Integer size);

    /** 点赞评论 */
    void likeComment(Long userId, Long commentId);

    /** 取消点赞评论 */
    void unlikeComment(Long userId, Long commentId);

    /** 获取评论点赞数 */
    Integer getCommentLikeCount(Long commentId);

    /** 删除评论（卖家/评论者可删，父评论级联软删子回复） */
    void deleteComment(Long userId, Long commentId);
}
