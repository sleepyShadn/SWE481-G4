package com.example.movie_web.service;

import com.example.movie_web.model.CreditCard;
import com.example.movie_web.model.Customer;
import com.example.movie_web.model.auth.AuthResponse;
import com.example.movie_web.model.auth.LoginRequest;
import com.example.movie_web.model.auth.RegisterRequest;
import com.example.movie_web.model.auth.UserResponse;
import com.example.movie_web.repository.CreditCardRepository;
import com.example.movie_web.repository.CustomerRepository;
import com.example.movie_web.security.JwtService;
import jakarta.transaction.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

/**
 * Service responsible for authentication-related business logic.
 *
 * Main responsibilities:
 * - Register new customers with their credit card information
 * - Validate login credentials against the customers table
 * - Generate JWT tokens for valid users
 * - Return the currently authenticated user information
 * - Handle stateless logout validation
 *
 * Notes:
 * - This project currently uses JWT-based stateless authentication
 * - A valid login returns a signed token plus basic user information
 * - Registration creates both a CreditCard record and a Customer record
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
     * Repository used to load and save customer records in the database.
     */
    private final CustomerRepository customerRepository;

    /**
     * Repository used to load and save credit card records in the database.
     */
    private final CreditCardRepository creditCardRepository;

    /**
     * Constructor injection for required dependencies.
     *
     * @param jwt JWT service used for token generation
     * @param customerRepository repository used to manage customer data
     * @param creditCardRepository repository used to manage credit card data
     */
    public AuthService(
            JwtService jwt,
            CustomerRepository customerRepository,
            CreditCardRepository creditCardRepository
    ) {
        this.jwt = jwt;
        this.customerRepository = customerRepository;
        this.creditCardRepository = creditCardRepository;
    }

    /**
     * Registers a new customer in the system.
     *
     * Flow:
     * 1. Check if the submitted email already exists
     * 2. Check if the submitted credit card ID already exists
     * 3. Create and save a new CreditCard entity
     * 4. Create and save a new Customer entity
     * 5. Return the registered user's basic information
     *
     * The method is transactional to ensure that both the credit card and
     * customer records are saved together. If one operation fails, the whole
     * registration process is rolled back.
     *
     * @param req registration request containing customer and credit card data
     * @return basic user information after successful registration
     * @throws RuntimeException if the email already exists
     * @throws RuntimeException if the credit card ID already exists
     */
    @Transactional
    public UserResponse register(RegisterRequest req) {
        // Prevent registering more than one customer with the same email
        if (customerRepository.existsByEmailIgnoreCase(req.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        // Prevent using the same credit card ID more than once
        if (creditCardRepository.existsById(req.getCreditCardId())) {
            throw new RuntimeException("Credit card already exists");
        }

        // Create credit card record from the registration request
        CreditCard creditCard = new CreditCard();
        creditCard.setId(req.getCreditCardId());
        creditCard.setFirstName(req.getCreditCardFirstName());
        creditCard.setLastName(req.getCreditCardLastName());
        creditCard.setExpiration(req.getCreditCardExpiration());

        // Save credit card before saving the customer who references it
        creditCardRepository.save(creditCard);

        // Create customer record from the registration request
        Customer customer = new Customer();
        customer.setFirstName(req.getFirstName());
        customer.setLastName(req.getLastName());
        customer.setCcId(req.getCreditCardId());
        customer.setAddress(req.getAddress());
        customer.setEmail(req.getEmail());
        customer.setPassword(req.getPassword());

        // Save the new customer in the database
        customerRepository.save(customer);

        // Return basic registered user information
        return new UserResponse(customer.getEmail(), "USER");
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
        // Load customer by email using case-insensitive lookup
        Customer customer = customerRepository.findByEmailIgnoreCase(req.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        // Validate submitted password against stored password
        // Current project setup uses plain-text comparison
        if (!req.getPassword().equals(customer.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        // Assign a default application role for authenticated customer
        String role = "USER";

        // Generate signed JWT token for the authenticated customer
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
     * Flow:
     * 1. Check if the authentication object exists and is authenticated
     * 2. Extract the authenticated user's email
     * 3. Extract the user's role from granted authorities
     * 4. Return basic user information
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

        // Return authenticated user details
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