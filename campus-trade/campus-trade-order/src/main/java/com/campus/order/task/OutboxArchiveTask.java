package com.campus.order.task;

import com.campus.order.service.OutboxArchiveService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 每小时把已完成且超过保留期的 Outbox 消息搬到归档表。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxArchiveTask {

    private final OutboxArchiveService outboxArchiveService;

    @Scheduled(fixedDelay = 3_600_000, initialDelay = 60_000)
    public void archive() {
        try {
            int count = outboxArchiveService.archiveCompleted();
            if (count > 0) {
                log.info("[Outbox归档] 本轮归档 {} 条", count);
            }
        } catch (Exception e) {
            log.error("[Outbox归档] 执行失败", e);
        }
    }
}
