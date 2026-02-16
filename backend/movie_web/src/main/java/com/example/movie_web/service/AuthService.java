package com.example.movie_web.service;

import com.example.movie_web.model.auth.AuthResponse;
import com.example.movie_web.model.auth.LoginRequest;
import com.example.movie_web.model.auth.UserResponse;
import com.example.movie_web.security.JwtService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

/**
 * Auth business logic.
 *
 * Current behavior:
 * - Uses hardcoded credentials for demo (admin@demo.com / admin123).
 * - Generates JWT token containing subject=email and claim role.
 *
 * TODO:
 * - Replace hardcoded login with DB-based authentication.
 * - Hash passwords (BCrypt) instead of plain text.
 * - Throw custom exceptions and map them to proper HTTP statuses (401, 403).
 */
@Service
public class AuthService {

    private final JwtService jwt;

    public AuthService(JwtService jwt) {
        this.jwt = jwt;
    }

    /**
     * Validates credentials and returns an AuthResponse with a JWT token.
     *
     * @param req login request payload (email + password)
     * @return AuthResponse including token and user data
     *
     * TODO:
     * - Replace this demo check with real validation logic.
     * - Do not throw RuntimeException; return 401 using ControllerAdvice.
     */
    public AuthResponse login(LoginRequest req) {

        // Demo only: hardcoded credentials
        if (!"admin@demo.com".equalsIgnoreCase(req.getEmail()) || !"admin123".equals(req.getPassword())) {
            // TODO: return 401 Unauthorized instead of generic RuntimeException
            throw new RuntimeException("Invalid credentials");
        }

        // Role could be read from DB later
        String role = "USER";

        // Generate JWT (subject=email, claim role)
        String token = jwt.generateToken(req.getEmail(), role);

        return new AuthResponse(
                token,
                "Bearer",
                jwt.expiresInSeconds(),
                new UserResponse(req.getEmail(), role)
        );
    }

    /**
     * Returns user info for the currently authenticated request.
     *
     * Authentication is created by JwtAuthFilter after validating the token.
     *
     * @param auth injected by Spring Security (null if not authenticated)
     * @return user response with email + role
     *
     * TODO:
     * - Replace RuntimeException with proper 401 handling.
     */
    public UserResponse me(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            // TODO: return 401 Unauthorized instead of RuntimeException
            throw new RuntimeException("Not authenticated");
        }

        // authentication.getName() == email we set in JwtAuthFilter
        String email = auth.getName();

        // role comes from GrantedAuthority set in JwtAuthFilter
        String role = auth.getAuthorities().stream()
                .findFirst()
                .map(a -> a.getAuthority())
                .orElse("USER");

        return new UserResponse(email, role);
    }
}
