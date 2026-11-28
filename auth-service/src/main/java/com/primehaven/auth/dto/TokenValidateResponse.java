package com.primehaven.auth.dto;

public class TokenValidateResponse {

    private boolean valid;
    private Long userId;
    private String username;
    private String email;
    private String role;
    private String message;

    public TokenValidateResponse() {
    }

    public TokenValidateResponse(boolean valid, Long userId, String username, String email, String role, String message) {
        this.valid = valid;
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.role = role;
        this.message = message;
    }

    public static TokenValidateResponse valid(Long userId, String username, String email, String role) {
        return new TokenValidateResponse(true, userId, username, email, role, "Token is valid");
    }

    public static TokenValidateResponse invalid(String message) {
        return new TokenValidateResponse(false, null, null, null, null, message);
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
