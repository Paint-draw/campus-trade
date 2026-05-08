package com.campus.common.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具类（必须显式传入 secret，不再使用硬编码密钥）
 */
@Slf4j
public class JwtUtil {

    /** 默认有效期：7天 */
    private static final long DEFAULT_EXPIRATION = 7 * 24 * 60 * 60 * 1000L;

    public static String generateToken(Long userId, String username, String role, String secret) {
        return generateToken(userId, username, role, secret, DEFAULT_EXPIRATION);
    }

    public static String generateToken(Long userId, String username, String role, String secret, long expirationMs) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("role", role);

        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder()
                .claims(claims)
                .subject(String.valueOf(userId))
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(key)
                .compact();
    }

    public static Claims parseToken(String token, String secret) {
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public static Long getUserId(String token, String secret) {
        Claims claims = parseToken(token, secret);
        return Long.valueOf(claims.get("userId").toString());
    }

    public static String getUsername(String token, String secret) {
        Claims claims = parseToken(token, secret);
        return (String) claims.get("username");
    }

    public static boolean validateToken(String token, String secret) {
        try {
            parseToken(token, secret);
            return true;
        } catch (Exception e) {
            log.warn("Token 验证失败: {}", e.getMessage());
            return false;
        }
    }
}
