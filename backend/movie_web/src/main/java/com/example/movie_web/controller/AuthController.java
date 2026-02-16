package com.example.movie_web.controller;

import com.example.movie_web.model.auth.AuthResponse;
import com.example.movie_web.model.auth.LoginRequest;
import com.example.movie_web.model.auth.UserResponse;
import com.example.movie_web.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication endpoints for the frontend.
 *
 * Base path: /api/auth
 * Endpoints:
 *
 * - POST /login: accepts email and password, returns JWT token and user info.
 * - POST /logout: (stateless) returns 204. Frontend should delete token.
 * - GET /me: returns current authenticated user's info (email, role) derived from JWT.
 *
 * Notes:
 * - This project currently uses JWT (stateless auth).
 * - /Login returns a JWT token.
 * - /Logout is mainly client-side (delete token). Server returns 204 for consistency.
 * - /me returns the authenticated user's identity derived from the token.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    /**
     * Login endpoint.
     *
     * Request:
     *  POST /api/auth/login
     *  Body: { "email": "...", "password": "..." }
     *
     * Response (200 OK):
     *  { token, type, expiresIn, user: { email, role } }
     *
     * TODO:
     * - Replace hardcoded credentials with DB lookup.
     * - Return proper HTTP status codes (401 for invalid credentials) instead of RuntimeException.
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(auth.login(req));
    }

    /**
     * Logout endpoint.
     *
     * Request:
     *  POST /api/auth/logout
     *
     * Response:
     *  204 No Content
     *
     * IMPORTANT:
     * - With JWT, logout is stateless. The server does not invalidate tokens by default.
     * - The frontend should delete the token from localStorage/sessionStorage.
     *
     * TODO :
     * - Implement token blacklist (Redis/DB) if you want real server-side logout.
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent().build();
    }

<<<<<<< HEAD
    // ===== Request/Response contracts (kept inside controller to avoid separate DTO files) =====

    public record LoginRequest(
            @Email @NotBlank String email,
            @NotBlank String password
    ) {}

    public record UserResponse(String email, String role) {}

    public record AuthResponse(
            String accessToken,
            String tokenType,
            long expiresIn,
            UserResponse user
    ) {}
}
=======
    /**
     * Returns the current authenticated user's data (derived from SecurityContext).
     *
     * Request:
     *  GET /api/auth/me
     *  Header: Authorization: Bearer <token>
     *
     * Response (200 OK):
     *  { email, role }
     *
     * TODO:
     * - If we need more user fields, include them after we have a real costumer store (DB).
     */
    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(Authentication authentication) {
        return ResponseEntity.ok(auth.me(authentication));
    }
}
>>>>>>> origin/main
