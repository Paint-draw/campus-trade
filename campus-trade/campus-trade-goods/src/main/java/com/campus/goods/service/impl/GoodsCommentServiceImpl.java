package com.campus.goods.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.common.constant.CommonConstants;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.PageResult;
import com.campus.common.result.ResultCode;
import com.campus.goods.dto.CommentPublishDTO;
import com.campus.goods.entity.CommentLike;
import com.campus.goods.entity.Goods;
import com.campus.goods.entity.GoodsComment;
import com.campus.goods.feign.UserFeignClient;
import com.campus.goods.mapper.GoodsCommentMapper;
import com.campus.goods.mapper.CommentLikeMapper;
import com.campus.goods.mq.NotificationMessageProducer;
import com.campus.goods.service.GoodsCommentService;
import com.campus.goods.service.GoodsService;
import com.campus.goods.vo.CommentVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class GoodsCommentServiceImpl extends ServiceImpl<GoodsCommentMapper, GoodsComment>
        implements GoodsCommentService {

    private final GoodsService goodsService;
    private final CommentLikeMapper commentLikeMapper;
    private final UserFeignClient userFeignClient;
    private final NotificationMessageProducer notificationProducer;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long publishComment(Long userId, CommentPublishDTO dto) {
        // 验证商品存在
        Goods goods = goodsService.getById(dto.getGoodsId());
        if (goods == null) {
            throw new BusinessException(ResultCode.GOODS_NOT_FOUND);
        }

        GoodsComment comment = new GoodsComment();
        comment.setGoodsId(dto.getGoodsId());
        comment.setUserId(userId);
        comment.setContent(dto.getContent());
        comment.setLikeCount(0);
        comment.setReplyCount(0);

        Long replyToUserId = null;
        if (dto.getParentId() != null) {
            // 回复评论
            GoodsComment parent = getById(dto.getParentId());
            if (parent == null) {
                throw new BusinessException(ResultCode.COMMENT_NOT_FOUND);
            }
            comment.setParentId(dto.getParentId());
            replyToUserId = dto.getReplyToUserId() != null ? dto.getReplyToUserId() : parent.getUserId();
            comment.setReplyToUserId(replyToUserId);
            // Redis 增加父评论回复数
            String replyCountKey = "comment:reply:count:" + dto.getParentId();
            redisTemplate.opsForValue().increment(replyCountKey);
        }

        save(comment);

        // MQ通知 - 评论商品通知卖家，回复通知被回复者
        try {
            if (dto.getParentId() == null && !userId.equals(goods.getUserId())) {
                notificationProducer.sendCommentNotify(goods.getUserId(), goods.getId(), goods.getTitle(), comment.getId());
            } else if (dto.getParentId() != null && replyToUserId != null && !userId.equals(replyToUserId)) {
                String replyNickname = getNicknameById(userId);
                notificationProducer.sendCommentReplyNotify(replyToUserId, goods.getId(), replyNickname, goods.getTitle(), comment.getId());
            }
        } catch (Exception e) {
            log.error("发送评论通知MQ失败: commentId={}", comment.getId(), e);
        }

        return comment.getId();
    }

    @Override
    public PageResult<CommentVO> getComments(Long goodsId, Integer page, Integer size) {
        // 只查一级评论
        Page<GoodsComment> p = page(new Page<>(page, size),
                new LambdaQueryWrapper<GoodsComment>()
                        .eq(GoodsComment::getGoodsId, goodsId)
                        .isNull(GoodsComment::getParentId)
                        .orderByDesc(GoodsComment::getCreateTime));

        List<CommentVO> records = p.getRecords().stream().map(c -> {
            CommentVO vo = toVO(c, null);
            // 加载子回复
            List<GoodsComment> replies = list(new LambdaQueryWrapper<GoodsComment>()
                    .eq(GoodsComment::getParentId, c.getId())
                    .orderByAsc(GoodsComment::getCreateTime));
            vo.setReplies(replies.stream().map(r -> toVO(r, null)).collect(Collectors.toList()));
            return vo;
        }).collect(Collectors.toList());

        return PageResult.of(p.getCurrent(), p.getSize(), p.getTotal(), records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void likeComment(Long userId, Long commentId) {
        GoodsComment comment = getById(commentId);
        if (comment == null) {
            throw new BusinessException(ResultCode.COMMENT_NOT_FOUND);
        }

        CommentLike exist = commentLikeMapper.selectOne(new LambdaQueryWrapper<CommentLike>()
                .eq(CommentLike::getCommentId, commentId)
                .eq(CommentLike::getUserId, userId));
        if (exist != null && exist.getStatus() == 1) {
            throw new BusinessException(ResultCode.COMMENT_ALREADY_LIKED);
        }

        // Redis 点赞计数
        String likeKey = CommonConstants.COMMENT_LIKE_COUNT_KEY + commentId;
        String userLikeKey = "comment:like:user:" + commentId + ":" + userId;
        redisTemplate.opsForValue().increment(likeKey);
        redisTemplate.opsForValue().set(userLikeKey, "1");

        // 异步更新MySQL
        try {
            if (exist != null) {
                exist.setStatus(1);
                commentLikeMapper.updateById(exist);
            } else {
                CommentLike like = new CommentLike();
                like.setCommentId(commentId);
                like.setUserId(userId);
                like.setStatus(1);
                commentLikeMapper.insert(like);
            }
        } catch (Exception e) {
            log.error("点赞入库失败: commentId={}, userId={}", commentId, userId, e);
        }

        // MQ通知
        if (!userId.equals(comment.getUserId())) {
            try {
                notificationProducer.sendCommentLikeNotify(comment.getUserId(), comment.getGoodsId(), commentId);
            } catch (Exception ex) {
                log.error("发送点赞通知失败", ex);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlikeComment(Long userId, Long commentId) {
        GoodsComment comment = getById(commentId);
        if (comment == null) {
            throw new BusinessException(ResultCode.COMMENT_NOT_FOUND);
        }

        CommentLike exist = commentLikeMapper.selectOne(new LambdaQueryWrapper<CommentLike>()
                .eq(CommentLike::getCommentId, commentId)
                .eq(CommentLike::getUserId, userId));
        if (exist == null || exist.getStatus() == 0) {
            throw new BusinessException(ResultCode.COMMENT_NOT_LIKED);
        }

        // Redis
        String likeKey = CommonConstants.COMMENT_LIKE_COUNT_KEY + commentId;
        String userLikeKey = "comment:like:user:" + commentId + ":" + userId;
        redisTemplate.opsForValue().decrement(likeKey);
        redisTemplate.delete(userLikeKey);

        exist.setStatus(0);
        commentLikeMapper.updateById(exist);
    }

    @Override
    public Integer getCommentLikeCount(Long commentId) {
        String likeKey = CommonConstants.COMMENT_LIKE_COUNT_KEY + commentId;
        Object cached = redisTemplate.opsForValue().get(likeKey);
        if (cached != null) {
            return Integer.valueOf(cached.toString());
        }
        GoodsComment comment = getById(commentId);
        return comment != null ? comment.getLikeCount() : 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long userId, Long commentId) {
        GoodsComment comment = getById(commentId);
        if (comment == null) throw new BusinessException(ResultCode.COMMENT_NOT_FOUND);

        // 验证权限：评论者本人 / 商品卖家 / 系统管理员(userId=0)
        Goods goods = goodsService.getById(comment.getGoodsId());
        if (goods == null) throw new BusinessException(ResultCode.GOODS_NOT_FOUND);
        boolean isAuthor = comment.getUserId().equals(userId);
        boolean isSeller = goods.getUserId().equals(userId);
        boolean isAdmin = userId != null && userId == 0L;
        if (!isAuthor && !isSeller && !isAdmin) throw new BusinessException(400, "无权删除此评论");

        // 如果是父评论（无parentId），级联软删所有子回复
        if (comment.getParentId() == null) {
            java.util.List<GoodsComment> replies = list(
                    new LambdaQueryWrapper<GoodsComment>()
                            .eq(GoodsComment::getParentId, commentId));
            for (GoodsComment reply : replies) {
                removeById(reply.getId()); // @TableLogic 自动软删
            }
        }
        removeById(commentId);
        // 清理 Redis 点赞数据
        try {
            redisTemplate.delete(CommonConstants.COMMENT_LIKE_COUNT_KEY + commentId);
            java.util.Set<String> likeKeys = redisTemplate.keys("comment:like:user:" + commentId + ":*");
            if (likeKeys != null && !likeKeys.isEmpty()) redisTemplate.delete(likeKeys);
            redisTemplate.delete("comment:reply:count:" + commentId);
        } catch (Exception e) { log.warn("清理评论Redis缓存失败", e); }
        log.info("[评论] 用户{}删除评论#{}, 级联删除{}条回复",
                userId, commentId, comment.getParentId() == null ? "含子回复" : "无");
    }

    private CommentVO toVO(GoodsComment comment, Long currentUserId) {
        CommentVO vo = new CommentVO();
        vo.setId(comment.getId());
        vo.setGoodsId(comment.getGoodsId());
        vo.setUserId(comment.getUserId());
        vo.setContent(comment.getContent());
        // 从Redis获取实时回复数
        String replyCountKey = "comment:reply:count:" + comment.getId();
        Object replyCached = redisTemplate.opsForValue().get(replyCountKey);
        if (replyCached != null) {
            vo.setReplyCount(Integer.valueOf(replyCached.toString()));
        } else {
            vo.setReplyCount(comment.getReplyCount() != null ? comment.getReplyCount() : 0);
        }
        vo.setCreateTime(comment.getCreateTime());
        vo.setReplyToUserId(comment.getReplyToUserId());

        // 从Redis获取实时点赞数
        String likeKey = CommonConstants.COMMENT_LIKE_COUNT_KEY + comment.getId();
        Object cached = redisTemplate.opsForValue().get(likeKey);
        if (cached != null) {
            vo.setLikeCount(Integer.valueOf(cached.toString()));
        } else {
            vo.setLikeCount(comment.getLikeCount() != null ? comment.getLikeCount() : 0);
        }

        // 检查当前用户是否已点赞
        if (currentUserId != null) {
            String userLikeKey = "comment:like:user:" + comment.getId() + ":" + currentUserId;
            vo.setIsLiked(Boolean.TRUE.equals(redisTemplate.hasKey(userLikeKey)));
        } else {
            vo.setIsLiked(false);
        }

        // 获取用户信息
        try {
            var result = userFeignClient.getUserInfo(comment.getUserId());
            if (result != null && result.getData() != null) {
                Map<String, Object> userInfo = result.getData();
                vo.setNickname((String) userInfo.get("nickname"));
                vo.setAvatar((String) userInfo.get("avatar"));
            }
        } catch (Exception e) {
            log.error("获取评论用户信息失败: userId={}", comment.getUserId(), e);
        }

        // 如果是回复，获取被回复者昵称
        if (comment.getReplyToUserId() != null) {
            try {
                var result = userFeignClient.getUserInfo(comment.getReplyToUserId());
                if (result != null && result.getData() != null) {
                    Map<String, Object> userInfo = result.getData();
                    vo.setReplyToNickname((String) userInfo.get("nickname"));
                }
            } catch (Exception e) {
                log.error("获取被回复用户信息失败: userId={}", comment.getReplyToUserId(), e);
            }
        }

        return vo;
    }

    private String getNicknameById(Long userId) {
        try {
            var result = userFeignClient.getUserInfo(userId);
            if (result != null && result.getData() != null) {
                return (String) result.getData().get("nickname");
            }
        } catch (Exception e) {
            log.error("获取用户昵称失败: userId={}", userId, e);
        }
        return "用户";
    }
}
