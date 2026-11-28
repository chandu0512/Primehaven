package com.primehaven.auth.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.primehaven.auth.dto.AuthResponse;
import com.primehaven.auth.dto.LoginRequest;
import com.primehaven.auth.dto.RegisterRequest;
import com.primehaven.auth.model.Role;
import com.primehaven.auth.security.JwtUtils;
import com.primehaven.auth.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtUtils jwtUtils;

    @Test
    void testRegisterEndpoint() throws Exception {
        RegisterRequest req = new RegisterRequest("testagent", "agent@primehaven.com", "Password@123", "Agent Test", "+1987654321", Role.ROLE_AGENT);
        AuthResponse resp = new AuthResponse("sample-token", 5L, "testagent", "agent@primehaven.com", Role.ROLE_AGENT, "Agent Test");

        when(authService.register(any(RegisterRequest.class))).thenReturn(resp);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("sample-token"))
                .andExpect(jsonPath("$.username").value("testagent"))
                .andExpect(jsonPath("$.role").value("ROLE_AGENT"));
    }

    @Test
    void testLoginEndpoint() throws Exception {
        LoginRequest req = new LoginRequest("testagent", "Password@123");
        AuthResponse resp = new AuthResponse("sample-login-token", 5L, "testagent", "agent@primehaven.com", Role.ROLE_AGENT, "Agent Test");

        when(authService.login(any(LoginRequest.class))).thenReturn(resp);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("sample-login-token"));
    }
}
