package com.example.movie_web.service;

import com.example.movie_web.model.auth.AuthResponse;
import com.example.movie_web.model.auth.LoginRequest;
import com.example.movie_web.model.auth.UserResponse;
import com.example.movie_web.security.JwtService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * AuthService.
 *
 * Purpose:
 * - Handle authentication logic for the application (login + current user info).
 * - Generate JWT tokens for valid users (stateless auth).
 * - Provide predictable responses aligned with frontend + tests.
 *
 * Auth Style:
 * - Stateless JWT authentication.
 * - The client stores the token and sends it on every request:
 *   Authorization: Bearer <token>
 *
 * API Mapping (via AuthController):
 * - POST   /api/v1/auth/login   -> login(req)
 * - POST   /api/v1/auth/logout  -> (stateless) controller returns 204, no server token invalidation
 * - GET    /api/v1/auth/me      -> me(authentication)
 *
 * Response Style:
 * - login: returns AuthResponse { token, type, expiresIn, user { email, role } }
 * - me: returns UserResponse { email, role }
 *
 * Notes:
 * - This is a MOCK implementation (hardcoded credentials).
 * - In later phases you should:
 *   (1) validate users from DB (customers table)
 *   (2) hash passwords (BCrypt)
 *   (3) throw proper exceptions mapped to 401/403 via ControllerAdvice
 *   (4) optionally support server-side logout (token blacklist / refresh tokens)
 */
@Service
public class AuthService {

    private final JwtService jwt;

    public AuthService(JwtService jwt) {
        this.jwt = jwt;
    }

    /**
     * Login user using email/password and generate JWT token.
     *
     * Controller API:
     *  POST /api/v1/auth/login
     *
     * Request Body (JSON):
     *  { "email": "admin@demo.com", "password": "admin123" }
     *
     * Behavior (Mock):
     * - Validates against hardcoded credentials.
     * - If valid: generates JWT token with subject=email and claim role.
     * - If invalid: throws RuntimeException ("Invalid credentials").
     *
     * Success Response (200):
     * {
     *   "token": "jwt...",
     *   "type": "Bearer",
     *   "expiresIn": 3600,
     *   "user": { "email": "admin@demo.com", "role": "USER" }
     * }
     *
     * Error Behavior (Current):
     * - Throws RuntimeException -> results in 5xx unless you map it.
     *
     * TODO:
     * - Return 401 Unauthorized on invalid credentials.
     * - Use DB-based authentication instead of hardcoded.
     */
    public AuthResponse login(LoginRequest req) {
        if (!"admin@demo.com".equalsIgnoreCase(req.getEmail()) || !"admin123".equals(req.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        String role = "USER";
        String token = jwt.generateToken(req.getEmail(), role);

        return new AuthResponse(
                token,
                "Bearer",
                jwt.expiresInSeconds(),
                new UserResponse(req.getEmail(), role)
        );
    }

    /**
     * Return current authenticated user info.
     *
     * Controller API:
     *  GET /api/v1/auth/me
     *
     * Request Headers:
     *  Authorization: Bearer <token>
     *
     * Behavior:
     * - Uses Spring Security Authentication object (populated by JwtAuthFilter).
     * - If authentication missing or not authenticated -> throws RuntimeException.
     * - Extracts:
     *   email = authentication.getName()
     *   role  = first authority or "USER"
     *
     * Success Response (200):
     *  { "email": "admin@demo.com", "role": "USER" }
     *
     * Error Behavior (Current):
     * - Throws RuntimeException -> results in 5xx unless mapped.
     *
     * TODO:
     * - Return 401 Unauthorized instead of throwing RuntimeException.
     */
    public UserResponse me(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            throw new RuntimeException("Not authenticated");
        }

        String email = auth.getName();
        String role = auth.getAuthorities().stream()
                .findFirst()
                .map(a -> a.getAuthority())
                .orElse("USER");

        return new UserResponse(email, role);
    }
        /**
     * Stateless JWT logout.
     *
     * Current behavior:
     * - No server-side invalidation is performed.
     * - Frontend must delete the token locally.
     * - Method exists so logout logic has a proper service layer home.
     *
     * Future upgrade options:
     * - blacklist access token
     * - revoke refresh token
     * - audit logout event
     */
    public void logout(String authHeader) {
        // no-op for stateless JWT
        // optional lightweight validation:
        if (authHeader != null && !authHeader.isBlank() && !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Invalid Authorization header");
        }
    }
}