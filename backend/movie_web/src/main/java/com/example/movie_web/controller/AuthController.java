package com.example.movie_web.controller;

import com.example.movie_web.model.auth.LoginRequest;
import com.example.movie_web.model.auth.RegisterRequest;
import com.example.movie_web.model.auth.UserResponse;
import com.example.movie_web.service.AuthService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller responsible for handling authentication-related HTTP requests.
 *
 * Main responsibilities:
 * - Receive registration requests from the client
 * - Receive login requests and create a server-side session
 * - Handle logout requests by invalidating the server-side session
 * - Return the currently authenticated user's information from the session
 *
 *
 * - This controller uses HttpSession instead of JWT/localStorage authentication
 * - The backend stores authenticated user information inside the server-side session
 * - The frontend does not store authentication tokens in localStorage
 *
 * Notes:
 * - This controller only handles request and response mapping
 * - The actual validation and lookup logic is handled inside AuthService
 * - Request validation is applied using @Valid before passing data to the service
 * - All endpoints are grouped under /api/v1/auth
 * - The /me endpoint is used by the Angular auth guard to protect frontend routes
 * - The /logout endpoint invalidates the backend session, effectively logging out the user
 * - The /register and /login endpoints are public and do not require authentication
 * 
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    /**
     * Service used to perform authentication-related business logic.
     */
    private final AuthService auth;

    /**
     * Session key used to store the authenticated user's email.
     */
    private static final String AUTH_USER = "AUTH_USER";

    /**
     * Session key used to store the authenticated user's role.
     */
    private static final String AUTH_ROLE = "AUTH_ROLE";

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
        return ResponseEntity.ok(auth.register(req));
    }

    /**
     * Authenticates a user using email and password.
     *
     * Flow:
     * 1. Receive login credentials from the request body
     * 2. Validate the request fields using @Valid
     * 3. Ask AuthService to verify the email and password
     * 4. If credentials are valid, store the authenticated user in the server-side session
     * 5. Return the authenticated user's basic information
     *
     * Important:
     * - No JWT token is returned
     * - No authentication token is stored in localStorage
     * - The backend session is the source of truth for authentication
     *
     * @param req login request containing email and password
     * @param session server-side HTTP session
     * @return response containing authenticated user information
     */
    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(
            @Valid @RequestBody LoginRequest req,
            HttpSession session
    ) {
        UserResponse user = auth.login(req);

        /*
         * Store only basic authentication identity in the server-side session.
         * The browser receives only the session cookie, not the user password or token.
         */
       session.setAttribute(AUTH_USER, user.getEmail());
       session.setAttribute(AUTH_ROLE, user.getRole());
        return ResponseEntity.ok(user);
    }

    /**
     * Returns the currently authenticated user's information.
     *
     * Flow:
     * 1. Read the server-side session
     * 2. Check whether AUTH_USER exists in the session
     * 3. If it exists, return the authenticated user's information
     * 4. If it does not exist, AuthService throws a not-authenticated error
     *
     * This endpoint is used by the Angular auth guard to protect routes.
     *
     * @param session server-side HTTP session
     * @return response containing authenticated user information
     */
    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(HttpSession session) {
        return ResponseEntity.ok(auth.me(session));
    }

    /**
     * Logs out the current user.
     *
     * Flow:
     * 1. Receive the current server-side session
     * 2. Invalidate the session
     * 3. Return 204 No Content
     *
     * This removes the user's authenticated state from the backend.
     *
     * @param session server-side HTTP session
     * @return empty response with 204 No Content status
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.noContent().build();
    }
}