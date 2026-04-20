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
 * REST controller that exposes authentication endpoints for the frontend.
 *
 * Base path:
 * - /api/v1/auth
 *
 * Endpoints:
 * - POST /login  -> authenticate user and return JWT token + user info
 * - POST /logout -> validate logout request and return 204 No Content
 * - GET /me      -> return the currently authenticated user's basic info
 *
 * Notes:
 * - This project uses JWT-based stateless authentication.
 * - Login is validated against the customers table through AuthService.
 * - Logout is stateless, so the server does not invalidate the token by default.
 *   The frontend is responsible for deleting the token from local storage/session storage.
 * - The /me endpoint reads the authenticated user from Spring Security's Authentication object,
 *   which is populated by the JWT filter after token validation.
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    /**
     * Authentication service that contains the actual auth business logic.
     */
    private final AuthService auth;

    /**
     * Constructor injection for authentication service.
     *
     * @param auth service responsible for login, logout, and current-user logic
     */
    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    /**
     * Authenticates a user using email and password.
     *
     * Request:
     * - POST /api/v1/auth/login
     * - Body: { "email": "...", "password": "..." }
     *
     * Response:
     * - 200 OK with:
     *   {
     *     "token": "...",
     *     "type": "Bearer",
     *     "expiresIn": 3600,
     *     "user": {
     *       "email": "...",
     *       "role": "USER"
     *     }
     *   }
     *
     * Failure cases:
     * - 400 Bad Request for invalid request body / validation failure
     * - 401 Unauthorized for invalid email or password
     *
     * @param req validated login request body
     * @return JWT auth response containing token and basic user info
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(auth.login(req));
    }

    /**
     * Handles logout for the current user.
     *
     * Request:
     * - POST /api/v1/auth/logout
     * - Optional header: Authorization: Bearer <token>
     *
     * Response:
     * - 204 No Content
     *
     * Important:
     * - JWT authentication is stateless, so logout does not invalidate the token on the server
     *   by default.
     * - The frontend should remove the stored token after successful logout.
     * - This endpoint currently validates header format only when the header is present.
     *
     * @param authHeader optional Authorization header from the request
     * @return empty 204 No Content response
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        auth.logout(authHeader);
        return ResponseEntity.noContent().build();
    }

    /**
     * Returns the currently authenticated user's basic information.
     *
     * Request:
     * - GET /api/v1/auth/me
     * - Header: Authorization: Bearer <token>
     *
     * Response:
     * - 200 OK with:
     *   {
     *     "email": "...",
     *     "role": "USER"
     *   }
     *
     * Failure cases:
     * - 401 Unauthorized if the user is not authenticated
     *
     * @param authentication current authentication object from Spring Security
     * @return authenticated user's email and role
     */
    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(Authentication authentication) {
        return ResponseEntity.ok(auth.me(authentication));
    }
}