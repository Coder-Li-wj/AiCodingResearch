package com.demo.util;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        String secret = "dGVzdC1zZWNyZXQtZm9yLWp3dC11dGlsLXRlc3RpbmctcHVycG9zZXMxMjM0";
        long expiration = 86400000L;
        jwtUtil = new JwtUtil(secret, expiration);
    }

    @Test
    void generateTokenShouldReturnNonEmptyString() {
        String token = jwtUtil.generateToken(1L, "testuser", 1L);

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void tokenShouldContainCorrectClaims() {
        String token = jwtUtil.generateToken(1L, "zhangjianguo", 10L);
        Claims claims = jwtUtil.parseToken(token);

        assertEquals("1", claims.getSubject());
        assertEquals("zhangjianguo", claims.get("username"));
        assertEquals(10L, ((Number) claims.get("storeId")).longValue());
    }

    @Test
    void isValidTokenShouldReturnTrueForFreshToken() {
        String token = jwtUtil.generateToken(1L, "testuser", 1L);

        assertFalse(jwtUtil.isTokenExpired(token));
    }

    @Test
    void isTokenExpiredShouldReturnTrueForExpiredToken() {
        String secret = "dGVzdC1zZWNyZXQtZm9yLWp3dC11dGlsLXRlc3RpbmctcHVycG9zZXMxMjM0";
        JwtUtil expiredJwtUtil = new JwtUtil(secret, -1000L);

        String token = expiredJwtUtil.generateToken(1L, "testuser", 1L);

        assertTrue(expiredJwtUtil.isTokenExpired(token));
    }

    @Test
    void isTokenExpiredShouldReturnTrueForInvalidToken() {
        assertTrue(jwtUtil.isTokenExpired("invalid-token"));
    }

    @Test
    void getUserIdFromTokenShouldReturnCorrectId() {
        String token = jwtUtil.generateToken(42L, "testuser", 1L);

        assertEquals(42L, jwtUtil.getUserIdFromToken(token));
    }

    @Test
    void getStoreIdFromTokenShouldReturnCorrectId() {
        String token = jwtUtil.generateToken(1L, "testuser", 99L);

        assertEquals(99L, jwtUtil.getStoreIdFromToken(token));
    }
}
