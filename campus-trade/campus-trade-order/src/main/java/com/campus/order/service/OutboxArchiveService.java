package com.campus.order.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.order.entity.OutboxMessage;
import com.campus.order.mapper.OutboxMessageMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 已完成 Outbox 消息归档到冷存表，避免主表膨胀。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OutboxArchiveService {

    private static final int RETENTION_DAYS = 7;
    private static final int BATCH_SIZE = 500;

    private final OutboxMessageMapper outboxMessageMapper;

    @Transactional(rollbackFor = Exception.class)
    public int archiveCompleted() {
        LocalDateTime deadline = LocalDateTime.now().minusDays(RETENTION_DAYS);
        List<OutboxMessage> batch = outboxMessageMapper.selectList(
                new LambdaQueryWrapper<OutboxMessage>()
                        .eq(OutboxMessage::getStatus, 1)
                        .lt(OutboxMessage::getUpdateTime, deadline)
                        .orderByAsc(OutboxMessage::getId)
                        .last("LIMIT " + BATCH_SIZE));
        if (batch.isEmpty()) {
            return 0;
        }

        outboxMessageMapper.insertArchive(batch);
        List<Long> ids = batch.stream().map(OutboxMessage::getId).collect(Collectors.toList());
        outboxMessageMapper.deleteBatchIds(ids);
        log.info("[Outbox归档] 已归档 {} 条消息", ids.size());
        return ids.size();
    }
}
