package com.primehaven.gateway.util;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilsGatewayTest {

    private JwtUtils jwtUtils;

    private static final String TEST_SECRET = "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";

    private SecretKey getKey() {
        byte[] keyBytes = Decoders.BASE64.decode(TEST_SECRET);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    private String generateTestToken() {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", 2L);
        claims.put("email", "sarah@primehaven.com");
        claims.put("role", "ROLE_AGENT");

        return Jwts.builder()
                .claims(claims)
                .subject("agent_sarah")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3600000L))
                .signWith(getKey())
                .compact();
    }

    @BeforeEach
    void setUp() {
        jwtUtils = new JwtUtils();
        ReflectionTestUtils.setField(jwtUtils, "jwtSecret", TEST_SECRET);
    }

    @Test
    void testValidateToken() {
        String token = generateTestToken();
        assertTrue(jwtUtils.validateToken(token));
    }

    @Test
    void testExtractUsername() {
        String token = generateTestToken();
        assertEquals("agent_sarah", jwtUtils.extractUsername(token));
    }

    @Test
    void testExtractRole() {
        String token = generateTestToken();
        assertEquals("ROLE_AGENT", jwtUtils.extractRole(token));
    }

    @Test
    void testInvalidToken() {
        assertFalse(jwtUtils.validateToken("garbage.token.value"));
    }
}
