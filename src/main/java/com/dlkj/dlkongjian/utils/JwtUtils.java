package com.dlkj.dlkongjian.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

public class JwtUtils {

    // 签名密钥：32 字节（MomentumSpaceSecretKeyLeslie13536906668）
    private static final String SECRET_STRING = "TW9tZW50dW1TcGFjZVNlY3JldEtleUxlc2xpZTEzNTM2OTA2NjY4";
    
    // 将字符串转为 SecretKey 对象
    private static final SecretKey KEY = Keys.hmacShaKeyFor(SECRET_STRING.getBytes(StandardCharsets.UTF_8));

    // Access Token 过期时间：2小时
    private static final long ACCESS_EXPIRE_TIME = 2 * 60 * 60 * 1000L;
    // Refresh Token 过期时间：7天
    private static final long REFRESH_EXPIRE_TIME = 7 * 24 * 60 * 60 * 1000L;

    /**
     * 生成 Access Token
     */
    public static String generateAccessToken(Map<String, Object> claims) {
        return Jwts.builder()
                .claims(claims)
                .expiration(new Date(System.currentTimeMillis() + ACCESS_EXPIRE_TIME))
                .signWith(KEY)
                .compact();
    }

    /**
     * 生成 Refresh Token
     */
    public static String generateRefreshToken(Long userId) {
        return Jwts.builder()
                .claim("id", userId)
                .expiration(new Date(System.currentTimeMillis() + REFRESH_EXPIRE_TIME))
                .signWith(KEY)
                .compact();
    }

    /**
     * 解析 JWT Token
     */
    public static Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(KEY)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}