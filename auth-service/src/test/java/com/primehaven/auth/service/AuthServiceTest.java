package com.primehaven.auth.service;

import com.primehaven.auth.dto.AuthResponse;
import com.primehaven.auth.dto.LoginRequest;
import com.primehaven.auth.dto.RegisterRequest;
import com.primehaven.auth.dto.TokenValidateResponse;
import com.primehaven.auth.model.Role;
import com.primehaven.auth.model.User;
import com.primehaven.auth.repository.UserRepository;
import com.primehaven.auth.security.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = new User();
        sampleUser.setId(10L);
        sampleUser.setUsername("testbuyer");
        sampleUser.setEmail("buyer@example.com");
        sampleUser.setPassword("encodedPassword");
        sampleUser.setFullName("Test Buyer");
        sampleUser.setPhoneNumber("+1234567890");
        sampleUser.setRole(Role.ROLE_CLIENT);
    }

    @Test
    void testRegisterSuccess() {
        RegisterRequest req = new RegisterRequest("testbuyer", "buyer@example.com", "Password@123", "Test Buyer", "+1234567890", Role.ROLE_CLIENT);

        when(userRepository.existsByUsername("testbuyer")).thenReturn(false);
        when(userRepository.existsByEmail("buyer@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Password@123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);
        when(jwtUtils.generateToken(10L, "testbuyer", "buyer@example.com", "ROLE_CLIENT")).thenReturn("mock-jwt-token");

        AuthResponse resp = authService.register(req);

        assertNotNull(resp);
        assertEquals("mock-jwt-token", resp.getToken());
        assertEquals("testbuyer", resp.getUsername());
        assertEquals("buyer@example.com", resp.getEmail());
        assertEquals(Role.ROLE_CLIENT, resp.getRole());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void testRegisterDuplicateUsernameThrows() {
        RegisterRequest req = new RegisterRequest("testbuyer", "buyer@example.com", "Password@123", "Test Buyer", "+1234567890", Role.ROLE_CLIENT);
        when(userRepository.existsByUsername("testbuyer")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> authService.register(req));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testLoginSuccess() {
        LoginRequest req = new LoginRequest("testbuyer", "Password@123");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken("testbuyer", "Password@123"));
        when(userRepository.findByUsernameOrEmail("testbuyer", "testbuyer")).thenReturn(Optional.of(sampleUser));
        when(jwtUtils.generateToken(10L, "testbuyer", "buyer@example.com", "ROLE_CLIENT")).thenReturn("login-jwt-token");

        AuthResponse resp = authService.login(req);

        assertNotNull(resp);
        assertEquals("login-jwt-token", resp.getToken());
        assertEquals(10L, resp.getId());
    }

    @Test
    void testValidateTokenValid() {
        when(jwtUtils.validateToken("valid-token")).thenReturn(true);
        when(jwtUtils.extractUserId("valid-token")).thenReturn(10L);
        when(jwtUtils.extractUsername("valid-token")).thenReturn("testbuyer");
        when(jwtUtils.extractEmail("valid-token")).thenReturn("buyer@example.com");
        when(jwtUtils.extractRole("valid-token")).thenReturn("ROLE_CLIENT");

        TokenValidateResponse resp = authService.validateToken("Bearer valid-token");

        assertTrue(resp.isValid());
        assertEquals(10L, resp.getUserId());
        assertEquals("testbuyer", resp.getUsername());
    }
}
