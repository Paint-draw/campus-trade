package com.campus.message.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.common.result.PageResult;
import com.campus.message.dto.SendMessageDTO;
import com.campus.message.entity.Message;
import com.campus.message.vo.MessageVO;
import com.campus.message.vo.SessionVO;

import java.util.List;

public interface MessageService extends IService<Message> {

    void sendMessage(Long senderId, SendMessageDTO dto);

    PageResult<MessageVO> getSessionMessages(Long userId, String sessionId, Integer page, Integer size);

    List<SessionVO> getSessions(Long userId);

    void markRead(Long userId, String sessionId);

    Integer getUnreadCount(Long userId);
}
