package com.campus.message.controller;

import com.campus.common.constant.CommonConstants;
import com.campus.common.result.PageResult;
import com.campus.common.result.Result;
import com.campus.message.dto.SendMessageDTO;
import com.campus.message.service.MessageService;
import com.campus.message.vo.MessageVO;
import com.campus.message.vo.SessionVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "消息接口")
@RestController
@RequestMapping("/message")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @Operation(summary = "发送消息")
    @PostMapping("/send")
    public Result<Void> send(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @Valid @RequestBody SendMessageDTO dto) {
        messageService.sendMessage(userId, dto);
        return Result.success();
    }

    @Operation(summary = "获取会话列表")
    @GetMapping("/sessions")
    public Result<List<SessionVO>> sessions(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId) {
        return Result.success(messageService.getSessions(userId));
    }

    @Operation(summary = "获取会话消息记录")
    @GetMapping("/session/{sessionId}")
    public Result<PageResult<MessageVO>> sessionMessages(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @PathVariable String sessionId,
            @RequestParam(name = "page", defaultValue = "1") Integer page,
            @RequestParam(name = "size", defaultValue = "20") Integer size) {
        return Result.success(messageService.getSessionMessages(userId, sessionId, page, size));
    }

    @Operation(summary = "标记会话已读")
    @PutMapping("/session/{sessionId}/read")
    public Result<Void> markRead(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId,
            @PathVariable String sessionId) {
        messageService.markRead(userId, sessionId);
        return Result.success();
    }

    @Operation(summary = "获取未读消息数")
    @GetMapping("/unread")
    public Result<Integer> unread(
            @RequestHeader(CommonConstants.USER_ID_HEADER) Long userId) {
        return Result.success(messageService.getUnreadCount(userId));
    }
}
