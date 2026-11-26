package com.campus.order.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OutboxRetryPolicyTest {

    @Test
    void backoffDoublesUntilCap() {
        assertEquals(20, OutboxRetryPolicy.backoffSeconds(1));
        assertEquals(40, OutboxRetryPolicy.backoffSeconds(2));
        assertEquals(80, OutboxRetryPolicy.backoffSeconds(3));
        assertEquals(160, OutboxRetryPolicy.backoffSeconds(4));
        assertEquals(300, OutboxRetryPolicy.backoffSeconds(5));
        assertEquals(300, OutboxRetryPolicy.backoffSeconds(6));
    }

    @Test
    void fifthFailureIsFinal() {
        assertFalse(OutboxRetryPolicy.isFinalFailure(4));
        assertTrue(OutboxRetryPolicy.isFinalFailure(5));
        assertTrue(OutboxRetryPolicy.isFinalFailure(6));
    }
}
