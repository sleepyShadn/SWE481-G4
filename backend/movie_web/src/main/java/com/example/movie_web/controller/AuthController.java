package com.example.movie_web.controller;

import com.example.movie_web.model.auth.AuthResponse;
import com.example.movie_web.model.auth.LoginRequest;
import com.example.movie_web.model.auth.RegisterRequest;
import com.example.movie_web.model.auth.UserResponse;
import com.example.movie_web.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Controller responsible for handling authentication-related HTTP requests.
 *
 * Main responsibilities:
 * - Receive registration requests from the client
 * - Receive login requests and return JWT authentication responses
 * - Handle logout requests
 * - Return the currently authenticated user's information
 *
 * Notes:
 * - This controller only handles request and response mapping
 * - The actual authentication logic is handled inside AuthService
 * - Request validation is applied using @Valid before passing data to the service
 * - All endpoints are grouped under /api/v1/auth
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    /**
     * Service used to perform authentication-related business logic.
     */
    private final AuthService auth;

    /**
     * Constructor injection for the authentication service.
     *
     * @param auth service responsible for registration, login, logout, and current user logic
     */
    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    /**
     * Registers a new user.
     *
     * Flow:
     * 1. Receive registration data from the request body
     * 2. Validate the request fields using @Valid
     * 3. Pass the registration request to AuthService
     * 4. Return the created user's basic information
     *
     * @param req registration request containing user and credit card data
     * @return response containing registered user information
     */
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest req) {
        // Delegate registration logic to AuthService
        return ResponseEntity.ok(auth.register(req));
    }

    /**
     * Authenticates a user using email and password.
     *
     * Flow:
     * 1. Receive login credentials from the request body
     * 2. Validate the request fields using @Valid
     * 3. Pass the login request to AuthService
     * 4. Return JWT token information and authenticated user data
     *
     * @param req login request containing email and password
     * @return response containing JWT token, token metadata, and user information
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        // Delegate login validation and token generation to AuthService
        return ResponseEntity.ok(auth.login(req));
    }

    /**
     * Logs out the current user.
     *
     * Since JWT authentication is stateless, logout does not remove a server-side
     * session. The service only validates the Authorization header format when it
     * is provided, while the frontend is responsible for deleting the token locally.
     *
     * Flow:
     * 1. Read the Authorization header if it exists
     * 2. Pass the header to AuthService for validation
     * 3. Return 204 No Content after successful logout handling
     *
     * @param authHeader optional Authorization header from the request
     * @return empty response with 204 No Content status
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        // Delegate logout header validation to AuthService
        auth.logout(authHeader);

        // Return successful empty response
        return ResponseEntity.noContent().build();
    }

    /**
     * Returns the currently authenticated user's information.
     *
     * The Authentication object is provided by Spring Security after the request
     * is authenticated successfully through the JWT filter.
     *
     * Flow:
     * 1. Receive the Authentication object from Spring Security
     * 2. Pass it to AuthService
     * 3. Return the authenticated user's basic information
     *
     * @param authentication current authenticated user context
     * @return response containing authenticated user information
     */
    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(Authentication authentication) {
        // Delegate current-user extraction logic to AuthService
        return ResponseEntity.ok(auth.me(authentication));
    }
}