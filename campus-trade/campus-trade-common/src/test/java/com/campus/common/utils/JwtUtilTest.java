package com.campus.common.utils;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtUtilTest {

    private static final String SECRET = "campus-trade-test-secret-key-0123456789";

    @Test
    void generateAndParseToken() {
        String token = JwtUtil.generateToken(1001L, "member1", "USER", SECRET);

        Claims claims = JwtUtil.parseToken(token, SECRET);
        assertEquals("1001", claims.getSubject());
        assertEquals(1001L, ((Number) claims.get("userId")).longValue());
        assertEquals("member1", claims.get("username"));
        assertEquals("USER", claims.get("role"));
        assertTrue(JwtUtil.validateToken(token, SECRET));
    }

    @Test
    void rejectTokenSignedByAnotherSecret() {
        String token = JwtUtil.generateToken(1001L, "member1", "USER", SECRET);

        assertFalse(JwtUtil.validateToken(token, "another-secret-key-0123456789abcdef"));
    }

    @Test
    void rejectExpiredToken() {
        String token = JwtUtil.generateToken(1001L, "member1", "USER", SECRET, -1000L);

        assertFalse(JwtUtil.validateToken(token, SECRET));
    }

    @Test
    void rejectTamperedToken() {
        String token = JwtUtil.generateToken(1001L, "member1", "USER", SECRET);

        assertFalse(JwtUtil.validateToken(token + "tampered", SECRET));
    }
}
