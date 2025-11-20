package com.example.auth.service.web.dto;

import java.util.List;

public class AuthDtos {
    public record LoginRequest(String username, String password) {}
    public record TokenResponse(String accessToken, String refreshToken) {}
    public record RegisterRequest(String username, String password, List<String> roles) {}
}
