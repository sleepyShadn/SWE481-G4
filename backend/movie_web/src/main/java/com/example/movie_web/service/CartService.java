package com.example.movie_web.service;

import com.example.movie_web.model.CartItem;
import com.example.movie_web.model.CheckoutRequest;
import com.example.movie_web.model.CreditCard;
import com.example.movie_web.model.Customer;
import com.example.movie_web.model.Movie;
import com.example.movie_web.model.Sale;
import com.example.movie_web.repository.CreditCardRepository;
import com.example.movie_web.repository.CustomerRepository;
import com.example.movie_web.repository.MovieRepository;
import com.example.movie_web.repository.SaleRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
public class CartService {

    private static final String CART_SESSION_KEY = "SHOPPING_CART";

    /*
     * Must match AuthService session key.
     * Login stores the authenticated user email in this session attribute.
     */
    private static final String AUTH_USER = "AUTH_USER";

    private final MovieRepository movieRepository;
    private final CustomerRepository customerRepository;
    private final SaleRepository saleRepository;
    private final CreditCardRepository creditCardRepository;
    private final EncryptionService encryptionService;

    public CartService(
            MovieRepository movieRepository,
            CustomerRepository customerRepository,
            SaleRepository saleRepository,
            CreditCardRepository creditCardRepository,
            EncryptionService encryptionService
    ) {
        this.movieRepository = movieRepository;
        this.customerRepository = customerRepository;
        this.saleRepository = saleRepository;
        this.creditCardRepository = creditCardRepository;
        this.encryptionService = encryptionService;
    }

    public ResponseEntity<?> getCart(HttpSession session) {
        List<Map<String, Object>> cart = getOrCreateCart(session);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", Map.of("cart", enrichCart(cart))
        ));
    }

    public ResponseEntity<?> addToCart(CartItem req, HttpSession session) {
        if (req == null || isBlank(req.getMovieId()) || req.getQuantity() == null || req.getQuantity() < 1) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "movieId is required and quantity must be >= 1"
            ));
        }

        String movieId = req.getMovieId().trim();
        int quantity = req.getQuantity();

        if (!movieRepository.existsById(movieId)) {
            return ResponseEntity.status(404).body(Map.of(
                    "success", false,
                    "message", "Movie not found"
            ));
        }

        List<Map<String, Object>> cart = getOrCreateCart(session);
        boolean found = false;

        for (Map<String, Object> item : cart) {
            String existingMovieId = toStr(item.get("movieId"));

            if (existingMovieId != null && existingMovieId.equalsIgnoreCase(movieId)) {
                int oldQuantity = toInt(item.get("quantity"));
                item.put("quantity", oldQuantity + quantity);
                found = true;
                break;
            }
        }

        if (!found) {
            Map<String, Object> item = new HashMap<>();
            item.put("movieId", movieId);
            item.put("quantity", quantity);
            cart.add(item);
        }

        session.setAttribute(CART_SESSION_KEY, cart);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Added to cart",
                "data", Map.of("cart", enrichCart(cart))
        ));
    }

    public ResponseEntity<?> updateQuantity(String movieId, int quantity, HttpSession session) {
        if (isBlank(movieId)) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "movieId is required"
            ));
        }

        if (quantity < 1) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "quantity must be >= 1"
            ));
        }

        List<Map<String, Object>> cart = getOrCreateCart(session);
        boolean updated = false;

        for (Map<String, Object> item : cart) {
            String existingMovieId = toStr(item.get("movieId"));

            if (existingMovieId != null && existingMovieId.equalsIgnoreCase(movieId.trim())) {
                item.put("quantity", quantity);
                updated = true;
                break;
            }
        }

        if (!updated) {
            return ResponseEntity.status(404).body(Map.of(
                    "success", false,
                    "message", "Movie not found in cart"
            ));
        }

        session.setAttribute(CART_SESSION_KEY, cart);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Quantity updated",
                "data", Map.of("cart", enrichCart(cart))
        ));
    }

    public ResponseEntity<?> removeFromCart(String movieId, HttpSession session) {
        if (isBlank(movieId)) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "movieId is required"
            ));
        }

        List<Map<String, Object>> cart = getOrCreateCart(session);

        boolean removed = cart.removeIf(item -> {
            String existingMovieId = toStr(item.get("movieId"));
            return existingMovieId != null && existingMovieId.equalsIgnoreCase(movieId.trim());
        });

        if (!removed) {
            return ResponseEntity.status(404).body(Map.of(
                    "success", false,
                    "message", "Movie not found in cart"
            ));
        }

        session.setAttribute(CART_SESSION_KEY, cart);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Removed from cart",
                "data", Map.of("cart", enrichCart(cart))
        ));
    }

    public ResponseEntity<?> clearCart(HttpSession session) {
        session.removeAttribute(CART_SESSION_KEY);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Cart cleared"
        ));
    }

    @Transactional
    public ResponseEntity<?> processCheckout(CheckoutRequest req, HttpSession session) {
        Object cartObj = session.getAttribute(CART_SESSION_KEY);

        if (!(cartObj instanceof List<?> rawCart) || rawCart.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Cart is empty"
            ));
        }

        if (req == null ||
                isBlank(req.getFirstName()) ||
                isBlank(req.getLastName()) ||
                isBlank(req.getCardNumber()) ||
                req.getExpirationDate() == null) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Missing required checkout fields"
            ));
        }

        /*
         * Step 1:
         * Validate the card against creditcards table.
         * This checks the card holder name, card number, and expiration date.
         *
         * Since the card number is stored in encrypted form, the system cannot
         * directly search by the submitted card number. Instead, it first finds
         * possible matching cards using the cardholder name and expiration date.
         */
        List<CreditCard> matchingCards = creditCardRepository
                .findByFirstNameIgnoreCaseAndLastNameIgnoreCaseAndExpiration(
                        req.getFirstName().trim(),
                        req.getLastName().trim(),
                        req.getExpirationDate()
                );

        CreditCard creditCard = null;

        /*
         * Each possible card is decrypted and compared with the card number
         * entered by the user during checkout. If a match is found, the card is
         * considered valid and the checkout process continues.
         */
        for (CreditCard card : matchingCards) {
            String decryptedCardNumber = encryptionService.decrypt(card.getId());

            if (decryptedCardNumber.equals(req.getCardNumber().trim())) {
                creditCard = card;
                break;
            }
        }

        if (creditCard == null) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Credit card number is incorrect"
            ));
        }

        /*
         * Step 2:
         * Get the logged-in customer from the session.
         *
         * Important:
         * Do NOT match the customer by card first name and last name.
         * The customer name and the cardholder name are allowed to be different.
         */
        Object emailObj = session.getAttribute(AUTH_USER);

        if (emailObj == null || isBlank(emailObj.toString())) {
            return ResponseEntity.status(401).body(Map.of(
                    "success", false,
                    "message", "Not authenticated"
            ));
        }

        Customer customer = customerRepository
                .findByEmailIgnoreCase(emailObj.toString())
                .orElse(null);

        if (customer == null) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Customer information is invalid"
            ));
        }

        /*
         * Step 3:
         * Optional safety check.
         * The logged-in customer must be linked to the submitted card ID.
         * This prevents one user from checking out using a random card from the database.
         *
         * After encryption, the submitted card number should not be compared
         * directly with the customer's stored card reference. Instead, the system
         * compares the customer's stored card ID with the encrypted card ID that
         * was matched and retrieved from the creditcards table.
         */
        if (customer.getCcId() == null ||
                !customer.getCcId().trim().equalsIgnoreCase(creditCard.getId().trim())) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "This credit card does not belong to the logged-in customer"
            ));
        }

        LocalDate saleDate = LocalDate.now();
        List<Integer> saleIds = new ArrayList<>();

        for (Object obj : rawCart) {
            if (!(obj instanceof Map<?, ?> item)) {
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "message", "Invalid cart format"
                ));
            }

            String movieId = toStr(item.get("movieId"));
            int quantity = toInt(item.get("quantity"));

            if (isBlank(movieId) || quantity < 1) {
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "message", "Invalid cart item"
                ));
            }

            if (!movieRepository.existsById(movieId)) {
                return ResponseEntity.status(404).body(Map.of(
                        "success", false,
                        "message", "Movie not found: " + movieId
                ));
            }

            for (int i = 0; i < quantity; i++) {
                Sale sale = new Sale();
                sale.setCustomerId(customer.getId());
                sale.setMovieId(movieId);
                sale.setSaleDate(saleDate);

                Sale saved = saleRepository.save(sale);
                saleIds.add(saved.getId());
            }
        }

        session.removeAttribute(CART_SESSION_KEY);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Checkout successful",
                "data", Map.of(
                        "saleDate", saleDate,
                        "customerId", customer.getId(),
                        "saleIds", saleIds
                )
        ));
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> getOrCreateCart(HttpSession session) {
        Object obj = session.getAttribute(CART_SESSION_KEY);

        if (obj instanceof List<?>) {
            return (List<Map<String, Object>>) obj;
        }

        List<Map<String, Object>> cart = new ArrayList<>();
        session.setAttribute(CART_SESSION_KEY, cart);
        return cart;
    }

    private List<Map<String, Object>> enrichCart(List<Map<String, Object>> cart) {
        List<Map<String, Object>> result = new ArrayList<>();

        for (Map<String, Object> item : cart) {
            String movieId = toStr(item.get("movieId"));
            int quantity = toInt(item.get("quantity"));

            Movie movie = movieRepository.findById(movieId).orElse(null);

            if (movie == null) {
                continue;
            }

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("movieId", movie.getId());
            row.put("title", movie.getTitle());
            row.put("year", movie.getYear());
            row.put("director", movie.getDirector());
            row.put("quantity", quantity);
            row.put("rating", movie.getRating() != null ? movie.getRating().getRating() : null);

            result.add(row);
        }

        return result;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static String toStr(Object value) {
        return value == null ? null : String.valueOf(value).trim();
    }

    private static int toInt(Object value) {
        if (value == null) return 0;
        if (value instanceof Integer i) return i;
        if (value instanceof Long l) return Math.toIntExact(l);
        if (value instanceof String s) {
            try {
                return Integer.parseInt(s.trim());
            } catch (Exception ignored) {
                return 0;
            }
        }
        return 0;
    }
}