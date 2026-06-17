package com.campus.goods.controller;

import com.campus.common.constant.CommonConstants;
import com.campus.common.result.PageResult;
import com.campus.common.result.Result;
import com.campus.goods.dto.CommentPublishDTO;
import com.campus.goods.service.GoodsCommentService;
import com.campus.goods.vo.CommentVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Api(tags = "商品评论接口")
@RestController
@RequestMapping("/goods/comment")
@RequiredArgsConstructor
public class CommentController {

    private final GoodsCommentService commentService;

    @ApiOperation("发表评论/回复")
    @PostMapping
    public Result<Long> publishComment(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @Valid @RequestBody CommentPublishDTO dto) {
        return Result.success(commentService.publishComment(userId, dto));
    }

    @ApiOperation("获取商品评论列表")
    @GetMapping("/{goodsId}")
    public Result<PageResult<CommentVO>> getComments(
            @RequestHeader(value = CommonConstants.USER_ID_HEADER, required = false) Long userId,
            @PathVariable Long goodsId,
            @RequestParam(name = "page", defaultValue = "1") Integer page,
            @RequestParam(name = "size", defaultValue = "10") Integer size) {
        return Result.success(commentService.getComments(goodsId, page, size));
    }

    @ApiOperation("点赞评论")
    @PostMapping("/{commentId}/like")
    public Result<Void> likeComment(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @PathVariable Long commentId) {
        commentService.likeComment(userId, commentId);
        return Result.success();
    }

    @ApiOperation("取消点赞评论")
    @DeleteMapping("/{commentId}/like")
    public Result<Void> unlikeComment(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @PathVariable Long commentId) {
        commentService.unlikeComment(userId, commentId);
        return Result.success();
    }

    @ApiOperation("获取评论userId（内部调用，供admin服务获取被举报评论的作者）")
    @GetMapping("/{commentId}/user-id")
    public Result<Long> getCommentUserId(@PathVariable Long commentId) {
        com.campus.goods.entity.GoodsComment c = commentService.getById(commentId);
        return c != null ? Result.success(c.getUserId()) : Result.fail("评论不存在");
    }

    @ApiOperation("删除评论（卖家/评论者本人可删，父评论级联删除子回复）")
    @DeleteMapping("/{commentId}")
    public Result<Void> deleteComment(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @PathVariable Long commentId) {
        commentService.deleteComment(userId, commentId);
        return Result.success();
    }
}
