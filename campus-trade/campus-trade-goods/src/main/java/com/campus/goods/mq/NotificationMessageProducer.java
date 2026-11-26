package com.campus.goods.mq;

import com.campus.common.constant.CommonConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 通知消息生产者 - 商品服务触发的通知通过MQ发送到消息服务
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationMessageProducer {

    private final RabbitTemplate rabbitTemplate;

    /** 发送评论通知 */
    public void sendCommentNotify(Long receiverId, Long goodsId, String goodsTitle, Long commentId) {
        Map<String, Object> msg = new HashMap<>();
        msg.put("userId", receiverId);
        msg.put("type", "COMMENT");
        msg.put("title", "新的评论");
        msg.put("content", "你的商品【" + goodsTitle + "】收到了新的评论");
        msg.put("relatedId", goodsId);
        rabbitTemplate.convertAndSend(CommonConstants.NOTIFICATION_EXCHANGE, CommonConstants.NOTIFICATION_KEY, msg);
        log.debug("发送评论通知: receiverId={}, goodsId={}", receiverId, goodsId);
    }

    /** 发送评论回复通知 */
    public void sendCommentReplyNotify(Long receiverId, Long goodsId, String replyNickname, String goodsTitle, Long commentId) {
        Map<String, Object> msg = new HashMap<>();
        msg.put("userId", receiverId);
        msg.put("type", "COMMENT_REPLY");
        msg.put("title", "新的回复");
        msg.put("content", replyNickname + " 回复了你在【" + goodsTitle + "】下的评论");
        msg.put("relatedId", goodsId);
        rabbitTemplate.convertAndSend(CommonConstants.NOTIFICATION_EXCHANGE, CommonConstants.NOTIFICATION_KEY, msg);
        log.debug("发送评论回复通知: receiverId={}, goodsId={}", receiverId, goodsId);
    }

    /** 发送评论点赞通知 */
    public void sendCommentLikeNotify(Long receiverId, Long goodsId, Long commentId) {
        Map<String, Object> msg = new HashMap<>();
        msg.put("userId", receiverId);
        msg.put("type", "COMMENT_LIKE");
        msg.put("title", "新的点赞");
        msg.put("content", "有人赞了你的评论");
        msg.put("relatedId", goodsId);
        rabbitTemplate.convertAndSend(CommonConstants.NOTIFICATION_EXCHANGE, CommonConstants.NOTIFICATION_KEY, msg);
        log.debug("发送评论点赞通知: receiverId={}, commentId={}", receiverId, commentId);
    }

    /** 发送关注通知 */
    public void sendFollowNotify(Long receiverId, String followerNickname) {
        Map<String, Object> msg = new HashMap<>();
        msg.put("userId", receiverId);
        msg.put("type", "FOLLOW");
        msg.put("title", "新的关注");
        msg.put("content", followerNickname + " 关注了你");
        msg.put("relatedId", receiverId);
        rabbitTemplate.convertAndSend(CommonConstants.NOTIFICATION_EXCHANGE, CommonConstants.NOTIFICATION_KEY, msg);
        log.debug("发送关注通知: receiverId={}", receiverId);
    }
}
