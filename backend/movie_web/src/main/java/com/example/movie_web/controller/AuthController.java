package com.example.movie_web.controller;

import com.example.movie_web.security.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Auth", description = "Authentication endpoints (JWT)")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final JwtService jwt;

    public AuthController(JwtService jwt) {
        this.jwt = jwt;
    }

    /**
     * Login and return JWT access token.
     *
     * Logic:
     * - Validate credentials (demo: hardcoded user)
     * - Generate JWT containing subject=email and claim=role
     * - Return token metadata + basic user info
     *
     * Request:
     * - Body: { "email": "...", "password": "..." }
     *
     * Response (200):
     * - { accessToken, tokenType, expiresIn, user{ email, role } }
     *
     * Errors:
     * - 401 if credentials are invalid (currently thrown as RuntimeException)
     *
     * NOTE: Demo-only credentials. Replace with DB lookup later.
     * TODO: Replace RuntimeException with proper 401 response + ApiError format.
     * FIXME: Role is hardcoded to USER. Read from DB later.
     */
    @Operation(
            summary = "Login",
            description = "Validates credentials and returns a JWT access token."
    )
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest req) {

        // NOTE: demo hardcoded credentials
        if (!"admin@demo.com".equalsIgnoreCase(req.email()) || !"admin123".equals(req.password())) {
            // TODO: return ResponseEntity.status(401).body(...) instead of RuntimeException
            throw new RuntimeException("Invalid credentials");
        }

        // FIXME: role is hardcoded for now
        String role = "USER";

        String token = jwt.generateToken(req.email(), role);

        return ResponseEntity.ok(
                new AuthResponse(
                        token,
                        "Bearer",
                        3600,
                        new UserResponse(req.email(), role)
                )
        );
    }

    /**
     * Returns current user info based on JWT.
     *
     * Requirements:
     * - Authorization: Bearer <token>
     * - JwtAuthFilter must validate token and set Authentication in SecurityContext.
     *
     * Response (200):
     * - { email, role }
     *
     * Errors:
     * - 401 if missing/invalid token (handled by Spring Security / filter)
     *
     * TODO: Extract role from JWT claims instead of hardcoding USER.
     * NOTE: If Authentication is null, your JwtAuthFilter is not setting SecurityContext.
     */
    @Operation(
            summary = "Current user",
            description = "Returns the authenticated user info based on the JWT token."
    )
    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            // NOTE: usually Spring Security blocks this earlier with 401
            throw new RuntimeException("Not authenticated");
        }

        // TODO: Read role from token/authorities
        return ResponseEntity.ok(new UserResponse(authentication.getName(), "USER"));
    }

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
