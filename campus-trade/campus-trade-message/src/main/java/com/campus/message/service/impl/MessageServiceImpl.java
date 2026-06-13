package com.campus.message.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.common.constant.CommonConstants;
import com.campus.common.result.PageResult;
import com.campus.message.dto.SendMessageDTO;
import com.campus.message.entity.Message;
import com.campus.message.mapper.MessageMapper;
import com.campus.message.mq.MessageMqProducer;
import com.campus.message.service.MessageService;
import com.campus.message.service.WebSocketPushService;
import com.campus.message.vo.MessageVO;
import com.campus.message.vo.SessionVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {

    private final WebSocketPushService pushService;
    private final MessageMqProducer mqProducer;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendMessage(Long senderId, SendMessageDTO dto) {
        String sessionId = buildSessionId(senderId, dto.getReceiverId());
        Message message = new Message();
        message.setSenderId(senderId);
        message.setReceiverId(dto.getReceiverId());
        message.setContent(dto.getContent());
        message.setType(dto.getType());
        message.setGoodsId(dto.getGoodsId());
        message.setSessionId(sessionId);
        message.setIsRead(0);
        save(message);

        // WebSocket 实时推送
        Map<String, Object> chatMsg = new HashMap<>();
        chatMsg.put("messageId", message.getId());
        chatMsg.put("senderId", message.getSenderId());
        chatMsg.put("receiverId", message.getReceiverId());
        chatMsg.put("content", message.getContent());
        chatMsg.put("type", message.getType());
        chatMsg.put("goodsId", message.getGoodsId());
        chatMsg.put("sessionId", message.getSessionId());
        chatMsg.put("createTime", message.getCreateTime());
        pushService.pushChatMessage(dto.getReceiverId(), chatMsg);

        // MQ异步处理（ES同步/离线推送等）
        try {
            mqProducer.sendChatMessage(message);
        } catch (Exception e) {
            log.error("发送聊天MQ消息失败: sessionId={}", sessionId, e);
        }
    }

    @Override
    public PageResult<MessageVO> getSessionMessages(Long userId, String sessionId, Integer page, Integer size) {
        // 标记已读
        baseMapper.markSessionRead(sessionId, userId);

        Page<Message> p = page(new Page<>(page, size),
                new LambdaQueryWrapper<Message>()
                        .eq(Message::getSessionId, sessionId)
                        .orderByAsc(Message::getCreateTime));
        List<MessageVO> records = p.getRecords().stream().map(m -> {
            MessageVO vo = new MessageVO();
            BeanUtil.copyProperties(m, vo);
            return vo;
        }).collect(Collectors.toList());
        return PageResult.of(p.getCurrent(), p.getSize(), p.getTotal(), records);
    }

    @Override
    public List<SessionVO> getSessions(Long userId) {
        List<Message> all = list(new LambdaQueryWrapper<Message>()
                .and(w -> w.eq(Message::getSenderId, userId).or().eq(Message::getReceiverId, userId))
                .orderByDesc(Message::getCreateTime));

        Map<String, Message> sessionLatest = new LinkedHashMap<>();
        for (Message m : all) {
            sessionLatest.putIfAbsent(m.getSessionId(), m);
        }

        List<String> sessionIds = new ArrayList<>(sessionLatest.keySet());
        Map<String, Long> unreadCountMap = Collections.emptyMap();
        if (!sessionIds.isEmpty()) {
            unreadCountMap = list(new LambdaQueryWrapper<Message>()
                    .in(Message::getSessionId, sessionIds)
                    .eq(Message::getReceiverId, userId)
                    .eq(Message::getIsRead, 0))
                    .stream()
                    .collect(Collectors.groupingBy(Message::getSessionId, Collectors.counting()));
        }

        List<SessionVO> result = new ArrayList<>();
        for (Map.Entry<String, Message> entry : sessionLatest.entrySet()) {
            Message m = entry.getValue();
            SessionVO vo = new SessionVO();
            vo.setSessionId(m.getSessionId());
            Long targetId = m.getSenderId().equals(userId) ? m.getReceiverId() : m.getSenderId();
            vo.setTargetUserId(targetId);
            vo.setLastMessage(m.getContent());
            vo.setLastTime(m.getCreateTime());
            vo.setUnreadCount(unreadCountMap.getOrDefault(m.getSessionId(), 0L).intValue());
            result.add(vo);
        }
        return result;
    }

    @Override
    public void markRead(Long userId, String sessionId) {
        baseMapper.markSessionRead(sessionId, userId);
    }

    @Override
    public Integer getUnreadCount(Long userId) {
        return (int) count(new LambdaQueryWrapper<Message>()
                .eq(Message::getReceiverId, userId)
                .eq(Message::getIsRead, 0));
    }

    private String buildSessionId(Long id1, Long id2) {
        long min = Math.min(id1, id2);
        long max = Math.max(id1, id2);
        return min + "_" + max;
    }
}
