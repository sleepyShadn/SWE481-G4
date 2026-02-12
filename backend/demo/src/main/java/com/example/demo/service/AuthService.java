package com.example.demo.service;

import com.example.demo.security.JwtService;
import com.example.demo.service.dto.auth.AuthResponse;
import com.example.demo.service.dto.auth.LoginRequest;
import com.example.demo.service.dto.auth.UserResponse;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final JwtService jwt;

    public AuthService(JwtService jwt) {
        this.jwt = jwt;
    }

    public AuthResponse login(LoginRequest req) {
        if (!"admin@demo.com".equalsIgnoreCase(req.email()) || !"admin123".equals(req.password())) {
            throw new RuntimeException("Invalid credentials");
        }

        String role = "USER";
        String token = jwt.generateToken(req.email(), role);

        return new AuthResponse(
                token,
                "Bearer",
                3600,
                new UserResponse(req.email(), role)
        );
    }

    public UserResponse me(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Not authenticated");
        }
        return new UserResponse(authentication.getName(), "USER");
    }
}
