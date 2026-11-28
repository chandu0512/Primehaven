package com.primehaven.auth.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilsTest {

    private JwtUtils jwtUtils;

    @BeforeEach
    void setUp() {
        jwtUtils = new JwtUtils();
        ReflectionTestUtils.setField(jwtUtils, "jwtSecret", "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970");
        ReflectionTestUtils.setField(jwtUtils, "jwtExpirationMs", 3600000L);
    }

    @Test
    void testGenerateAndValidateToken() {
        String token = jwtUtils.generateToken(1L, "agent_sarah", "sarah@primehaven.com", "ROLE_AGENT");
        assertNotNull(token);
        assertTrue(jwtUtils.validateToken(token));

        assertEquals("agent_sarah", jwtUtils.extractUsername(token));
        assertEquals("sarah@primehaven.com", jwtUtils.extractEmail(token));
        assertEquals("ROLE_AGENT", jwtUtils.extractRole(token));
        assertEquals(1L, jwtUtils.extractUserId(token));
    }

    @Test
    void testInvalidToken() {
        assertFalse(jwtUtils.validateToken("invalid.token.here"));
    }
}
