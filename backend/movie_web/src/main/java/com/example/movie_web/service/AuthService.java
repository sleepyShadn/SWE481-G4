package com.example.movie_web.service;

import com.example.movie_web.model.Customer;
import com.example.movie_web.model.auth.AuthResponse;
import com.example.movie_web.model.auth.LoginRequest;
import com.example.movie_web.model.auth.UserResponse;
import com.example.movie_web.repository.CustomerRepository;
import com.example.movie_web.security.JwtService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

/**
 * Service responsible for authentication-related business logic.
 *
 * Main responsibilities:
 * - Validate login credentials against the customers table
 * - Generate JWT tokens for valid users
 * - Return the currently authenticated user information
 * - Handle stateless logout validation
 *
 * Notes:
 * - This project currently uses JWT-based stateless authentication
 * - A valid login returns a signed token plus basic user information
 * - Password comparison is currently plain-text because the database stores
 *   passwords as plain text in the current project setup
 * - In a production-ready system, passwords should be hashed using BCrypt
 */
@Service
public class AuthService {

    /**
     * JWT helper used to generate signed access tokens.
     */
    private final JwtService jwt;

    /**
     * Repository used to load customer records from the database.
     */
    private final CustomerRepository customerRepository;

    /**
     * Constructor injection for required dependencies.
     *
     * @param jwt JWT service used for token generation
     * @param customerRepository repository used to query customers by email
     */
    public AuthService(JwtService jwt, CustomerRepository customerRepository) {
        this.jwt = jwt;
        this.customerRepository = customerRepository;
    }

    /**
     * Authenticates a user using email and password.
     *
     * Flow:
     * 1. Find the customer by email
     * 2. If email is not found, throw login error
     * 3. Compare submitted password with stored password
     * 4. If password is wrong, throw login error
     * 5. Generate JWT token
     * 6. Return token + user details
     *
     * @param req login request containing email and password
     * @return authentication response with JWT token and user data
     * @throws RuntimeException when email does not exist or password is wrong
     */
    public AuthResponse login(LoginRequest req) {
        // Load customer by email (case-insensitive lookup)
        Customer customer = customerRepository.findByEmailIgnoreCase(req.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        // Validate submitted password against stored password
        // Current project setup uses plain-text comparison
        if (!req.getPassword().equals(customer.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        // Assign a default application role for authenticated customer
        String role = "USER";

        // Generate signed JWT token
        String token = jwt.generateToken(customer.getEmail(), role);

        // Return token + metadata + user payload
        return new AuthResponse(
                token,
                "Bearer",
                jwt.expiresInSeconds(),
                new UserResponse(customer.getEmail(), role)
        );
    }

    /**
     * Returns information about the currently authenticated user.
     *
     * The Authentication object is populated by Spring Security after the JWT
     * is parsed successfully by the JWT filter.
     *
     * @param auth current authentication object from Spring Security
     * @return basic authenticated user information
     * @throws RuntimeException if the request is not authenticated
     */
    public UserResponse me(Authentication auth) {
        // Reject requests with no authenticated user
        if (auth == null || !auth.isAuthenticated()) {
            throw new RuntimeException("Not authenticated");
        }

        // Extract authenticated email from the security context
        String email = auth.getName();

        // Extract first authority as role, fallback to USER if missing
        String role = auth.getAuthorities().stream()
                .findFirst()
                .map(a -> a.getAuthority())
                .orElse("USER");

        return new UserResponse(email, role);
    }

    /**
     * Stateless logout handler.
     *
     * Since JWT authentication is stateless, logout does not invalidate a token
     * on the server by default. The frontend is responsible for deleting the
     * token locally.
     *
     * This method only validates the Authorization header format when present.
     *
     * @param authHeader Authorization header value from the request
     * @throws RuntimeException if the header is present but malformed
     */
    public void logout(String authHeader) {
        // If a header is present, it must follow Bearer token format
        if (authHeader != null && !authHeader.isBlank() && !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Invalid Authorization header");
        }
    }
}