package com.example.movie_web.service;

import com.example.movie_web.model.CreditCard;
import com.example.movie_web.model.Customer;
import com.example.movie_web.model.auth.LoginRequest;
import com.example.movie_web.model.auth.RegisterRequest;
import com.example.movie_web.model.auth.UserResponse;
import com.example.movie_web.repository.CreditCardRepository;
import com.example.movie_web.repository.CustomerRepository;
import jakarta.servlet.http.HttpSession;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

/**
 * Service responsible for authentication-related business logic.
 *
 * Main responsibilities:
 * - Register new customers with their credit card information
 * - Validate login credentials against the customers table
 * - Return authenticated user information based on the server-side session
 *
 * Phase 6 authentication approach:
 * - This service does not generate JWT tokens
 * - Authentication state is stored in the backend session
 * - The frontend must not store tokens or login state in localStorage
 *
 * Notes:
 * - Registration creates both a CreditCard record and a Customer record
 * - Password comparison is currently plain-text because the database stores
 *   passwords as plain text in the current project setup
 * - In a production-ready system, passwords should be hashed using BCrypt
 */
@Service
public class AuthService {

    /**
     * Session key used to read the authenticated user's email.
     */
    private static final String AUTH_USER = "AUTH_USER";

    /**
     * Session key used to read the authenticated user's role.
     */
    private static final String AUTH_ROLE = "AUTH_ROLE";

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
     * @param customerRepository repository used to manage customer data
     * @param creditCardRepository repository used to manage credit card data
     */
    public AuthService(
            CustomerRepository customerRepository,
            CreditCardRepository creditCardRepository
    ) {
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
        if (customerRepository.existsByEmailIgnoreCase(req.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        if (creditCardRepository.existsById(req.getCreditCardId())) {
            throw new RuntimeException("Credit card already exists");
        }

        CreditCard creditCard = new CreditCard();
        creditCard.setId(req.getCreditCardId());
        creditCard.setFirstName(req.getCreditCardFirstName());
        creditCard.setLastName(req.getCreditCardLastName());
        creditCard.setExpiration(req.getCreditCardExpiration());

        creditCardRepository.save(creditCard);

        Customer customer = new Customer();
        customer.setFirstName(req.getFirstName());
        customer.setLastName(req.getLastName());
        customer.setCcId(req.getCreditCardId());
        customer.setAddress(req.getAddress());
        customer.setEmail(req.getEmail());
        customer.setPassword(req.getPassword());

        customerRepository.save(customer);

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
     * 5. Return basic authenticated user information
     *
     * Important:
     * - This method does not create a JWT token
     * - The controller stores the returned user identity in the server-side session
     *
     * @param req login request containing email and password
     * @return authenticated user's basic information
     * @throws RuntimeException when email does not exist or password is wrong
     */
    public UserResponse login(LoginRequest req) {
        Customer customer = customerRepository.findByEmailIgnoreCase(req.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        if (!req.getPassword().equals(customer.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        return new UserResponse(customer.getEmail(), "USER");
    }

    /**
     * Returns information about the currently authenticated user.
     *
     * Flow:
     * 1. Read the authenticated user's email from the server-side session
     * 2. Read the authenticated user's role from the server-side session
     * 3. If no authenticated user exists, reject the request
     * 4. Return basic user information
     *
     * This method is used by /api/v1/auth/me.
     * The Angular route guard calls that endpoint to verify whether the user
     * has a valid backend session before allowing protected page access.
     *
     * @param session current server-side HTTP session
     * @return basic authenticated user information
     * @throws RuntimeException if the request is not authenticated
     */
    public UserResponse me(HttpSession session) {
        Object email = session.getAttribute(AUTH_USER);
        Object role = session.getAttribute(AUTH_ROLE);

        if (email == null) {
            throw new RuntimeException("Not authenticated");
        }

        return new UserResponse(email.toString(), role == null ? "USER" : role.toString());
    }
}