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
 * - Registration creates a customer and links it to a credit card
 * - If the credit card already exists, the system reuses it instead of rejecting registration
 * - Password comparison is currently plain-text because the database stores
 *   passwords as plain text in the current project setup
 * - In a production-ready system, passwords should be hashed using BCrypt
 */
@Service
public class AuthService {

    private static final String AUTH_USER = "AUTH_USER";
    private static final String AUTH_ROLE = "AUTH_ROLE";

    private final CustomerRepository customerRepository;
    private final CreditCardRepository creditCardRepository;
    private final EncryptionService encryptionService;

    public AuthService(
            CustomerRepository customerRepository,
            CreditCardRepository creditCardRepository,
            EncryptionService encryptionService
    ) {
        this.customerRepository = customerRepository;
        this.creditCardRepository = creditCardRepository;
        this.encryptionService = encryptionService;
    }

    /**
     * Registers a new customer in the system.
     *
     * Flow:
     * 1. Check if the submitted email already exists
     * 2. Check if the submitted credit card already exists
     * 3. If the credit card exists, reuse it
     * 4. If the credit card does not exist, create it
     * 5. Create and save a new Customer entity
     * 6. Return the registered user's basic information
     *
     * @param req registration request containing customer and credit card data
     * @return basic user information after successful registration
     * @throws RuntimeException if the email already exists
     */
    @Transactional
    public UserResponse register(RegisterRequest req) {
        if (customerRepository.existsByEmailIgnoreCase(req.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        /*
         * Encrypt the submitted credit card number before storing or searching.
         * The encrypted value will be used as the stored credit card ID.
         */
        String encryptedCardNumber =
                encryptionService.encrypt(req.getCreditCardId());

        CreditCard creditCard = creditCardRepository
                .findById(encryptedCardNumber)
                .orElseGet(() -> {
                    CreditCard newCreditCard = new CreditCard();

                    /*
                     * Store the encrypted credit card number instead of the
                     * plain-text card number for improved security.
                     */
                    newCreditCard.setId(encryptedCardNumber);

                    newCreditCard.setFirstName(req.getCreditCardFirstName());
                    newCreditCard.setLastName(req.getCreditCardLastName());
                    newCreditCard.setExpiration(req.getCreditCardExpiration());

                    return creditCardRepository.save(newCreditCard);
                });

        Customer customer = new Customer();
        customer.setFirstName(req.getFirstName());
        customer.setLastName(req.getLastName());

        /*
         * The customer references the encrypted credit card ID.
         */
        customer.setCcId(creditCard.getId());

        customer.setAddress(req.getAddress());
        customer.setEmail(req.getEmail());
        customer.setPassword(req.getPassword());

        customerRepository.save(customer);

        return new UserResponse(customer.getEmail(), "USER");
    }

    /**
     * Authenticates a user using email and password.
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