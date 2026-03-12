package com.dlkj.dlkongjian.utils;

import org.junit.jupiter.api.Test;

import io.jsonwebtoken.Claims;

public class JwtUtilsTest {
    @Test
    public void testJwt() {
        // 生成 token
        String token = JwtUtils.generateRefreshToken(1010L);
        System.out.println("Generated Token: " + token);
    }

    @Test
    public void testParseToken() {
        String token = "eyJhbGciOiJIUzM4NCJ9.eyJpZCI6MTAxMCwiZXhwIjoxNzczNjgxMTQyfQ.py-kQhwA_OIgQGg3IjmJgBmOa5O4A1mPmyxcUGbF9mZTY8xxEnrE0R2Fb8NaMURX";
        Claims claims = JwtUtils.parseToken(token);
        System.out.println("Parsed User ID: " + claims.get("id"));
    }
}
