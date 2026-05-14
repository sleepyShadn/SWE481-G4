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

import java.util.List;

/**
 * Handles customer authentication and registration business logic.
 *
 * Main responsibilities:
 * - Register new customers.
 * - Store credit card numbers in encrypted form.
 * - Reuse an existing encrypted credit card record when the same card already exists.
 * - Validate customer login credentials.
 * - Return the authenticated user's session information.
 *
 * Authentication approach:
 * - The project uses server-side sessions.
 * - No JWT token is returned from this service.
 * - The authenticated user's email is stored in the HTTP session using AUTH_USER.
 * - The authenticated user's role is stored in the HTTP session using AUTH_ROLE.
 *
 * Security note:
 * - Credit card numbers are never stored as plain text.
 * - AES-GCM encryption uses a random IV, so encrypting the same card twice creates
 *   different encrypted values.
 * - Because of that, the service cannot search for an existing card by encrypting
 *   the submitted card again.
 * - Instead, it searches by cardholder name and expiration date, then safely decrypts
 *   possible matches and compares them with the submitted raw card number.
 */
@Service
public class AuthService {

    /**
     * Session key used to store the authenticated customer's email.
     * This must match the key used by the authentication controller/filter.
     */
    private static final String AUTH_USER = "AUTH_USER";

    /**
     * Session key used to store the authenticated customer's role.
     * Current project users are treated as USER.
     */
    private static final String AUTH_ROLE = "AUTH_ROLE";

    private final CustomerRepository customerRepository;
    private final CreditCardRepository creditCardRepository;
    private final EncryptionService encryptionService;

    /**
     * Creates AuthService with required repositories and encryption support.
     *
     * @param customerRepository repository for customer records
     * @param creditCardRepository repository for credit card records
     * @param encryptionService service used to encrypt/decrypt credit card numbers
     */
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
     * Registers a new customer and links the customer to an encrypted credit card.
     *
     * Registration flow:
     * 1. Reject the request if the email already exists.
     * 2. Read the submitted raw credit card number.
     * 3. Search for an already-stored encrypted credit card with the same cardholder
     *    name, expiration date, and decrypted card number.
     * 4. If a matching card exists, reuse it.
     * 5. If no matching card exists, encrypt the submitted card number and create a
     *    new credit card row.
     * 6. Create the customer row and store the encrypted card ID in customer.ccId.
     * 7. Return a simple user response.
     *
     * Important:
     * - The raw card number is only used temporarily during registration.
     * - The database stores the encrypted card value in creditcards.id and customers.ccId.
     *
     * @param req validated registration request from the controller
     * @return registered user's email and role
     * @throws RuntimeException if the submitted email already exists
     */
    @Transactional
    public UserResponse register(RegisterRequest req) {
        if (customerRepository.existsByEmailIgnoreCase(req.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        String rawCardNumber = req.getCreditCardId().trim();

        /*
         * AES-GCM encryption uses a random IV, so encrypting the same card twice
         * produces different encrypted strings.
         *
         * Because of that, this code must NOT do:
         * creditCardRepository.findById(encryptionService.encrypt(rawCardNumber))
         *
         * That would fail because the new encrypted value would not match the old
         * encrypted value for the same card.
         */
        CreditCard creditCard = findExistingEncryptedCard(req, rawCardNumber);

        if (creditCard == null) {
            String encryptedCardNumber = encryptionService.encrypt(rawCardNumber);

            CreditCard newCreditCard = new CreditCard();
            newCreditCard.setId(encryptedCardNumber);
            newCreditCard.setFirstName(req.getCreditCardFirstName().trim());
            newCreditCard.setLastName(req.getCreditCardLastName().trim());
            newCreditCard.setExpiration(req.getCreditCardExpiration());

            creditCard = creditCardRepository.save(newCreditCard);
        }

        Customer customer = new Customer();
        customer.setFirstName(req.getFirstName().trim());
        customer.setLastName(req.getLastName().trim());
        customer.setCcId(creditCard.getId());
        customer.setAddress(req.getAddress().trim());
        customer.setEmail(req.getEmail().trim());
        customer.setPassword(req.getPassword());

        customerRepository.save(customer);

        return new UserResponse(customer.getEmail(), "USER");
    }

    /**
     * Searches for an existing encrypted credit card that matches the submitted
     * registration card.
     *
     * Why this method is needed:
     * - Since AES-GCM produces a different encrypted value each time, the service
     *   cannot directly compare encrypted strings.
     * - It first narrows the search by cardholder first name, last name, and expiration.
     * - Then it safely decrypts each candidate and compares the decrypted value with
     *   the raw card number submitted by the user.
     *
     * The method uses tryDecrypt() instead of decrypt() so old or invalid plain-text
     * credit card rows do not crash registration.
     *
     * @param req registration request containing cardholder metadata
     * @param rawCardNumber raw card number submitted by the user
     * @return matching CreditCard if found; otherwise null
     */
    private CreditCard findExistingEncryptedCard(RegisterRequest req, String rawCardNumber) {
        List<CreditCard> possibleCards = creditCardRepository
                .findByFirstNameIgnoreCaseAndLastNameIgnoreCaseAndExpiration(
                        req.getCreditCardFirstName().trim(),
                        req.getCreditCardLastName().trim(),
                        req.getCreditCardExpiration()
                );

        for (CreditCard card : possibleCards) {
            String decrypted = encryptionService.tryDecrypt(card.getId());

            if (rawCardNumber.equals(decrypted)) {
                return card;
            }
        }

        return null;
    }

    /**
     * Authenticates a customer using email and password.
     *
     * Current project behavior:
     * - Passwords are compared as plain text because the existing dataset stores
     *   passwords as plain text.
     *
     * Production note:
     * - Real applications should hash passwords using BCrypt or a similar password
     *   hashing algorithm.
     *
     * @param req login request containing email and password
     * @return authenticated user's email and role
     * @throws RuntimeException if the email does not exist or password is incorrect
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
     * Returns the currently authenticated user from the HTTP session.
     *
     * This method does not query the database. It only checks whether the session
     * contains the authenticated user's email.
     *
     * @param session current HTTP session
     * @return authenticated user's email and role
     * @throws RuntimeException if the session does not contain an authenticated user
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