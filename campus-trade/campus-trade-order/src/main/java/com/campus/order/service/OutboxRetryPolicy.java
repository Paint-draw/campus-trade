package com.campus.order.service;

/**
 * Outbox 投递重试策略：10s 起步指数退避，300s 封顶，最多 5 次。
 */
public final class OutboxRetryPolicy {

    public static final int MAX_RETRY = 5;
    public static final long BASE_SECONDS = 10;
    public static final long CAP_SECONDS = 300;

    private OutboxRetryPolicy() {
    }

    public static long backoffSeconds(int retryCount) {
        long seconds = BASE_SECONDS * (1L << Math.min(retryCount, 5));
        return Math.min(seconds, CAP_SECONDS);
    }

    public static boolean isFinalFailure(int retryCount) {
        return retryCount >= MAX_RETRY;
    }
}
