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

/**
 * CartService.
 *
 * Purpose:
 * - Provide business logic for cart and checkout features.
 * - Store cart items inside the user HTTP session instead of the database.
 * - Validate movie existence before adding items to the cart.
 * - Validate checkout information using customers and creditcards tables.
 * - Create sale records after successful checkout.
 *
 * Data Source (Current):
 * - PostgreSQL "moviedb" through Spring Data JPA repositories.
 * - MovieRepository is used to verify and enrich cart movie data.
 * - CustomerRepository is used to match customer checkout information.
 * - CreditCardRepository is used to match credit card details exactly.
 * - SaleRepository is used to save completed purchases.
 *
 * Cart Flow:
 * - Controller receives cart HTTP request.
 * - Controller calls this service.
 * - Service reads or creates the cart from HttpSession.
 * - Service validates movieId and quantity.
 * - Service updates the session cart.
 * - Returned cart items are enriched with movie title, year, director, and rating.
 *
 * Checkout Flow:
 * - Controller receives checkout HTTP request.
 * - Service checks that the session cart is not empty.
 * - Service validates required checkout fields.
 * - Service matches credit card data with the creditcards table.
 * - Service matches customer data with the customers table.
 * - Service creates one Sale row per movie quantity.
 * - Service clears the session cart after successful checkout.
 *
 * Important Checkout Rule:
 * - Expiration date is required.
 * - The expiration date is only matched with the database.
 * - The system does not reject old expiration dates based on today's date.
 *
 * API Mapping (via CartController):
 * - GET    /api/v1/cart
 *   -> getCart()
 *
 * - POST   /api/v1/cart
 *   -> addToCart()
 *
 * - PUT    /api/v1/cart/{movieId}
 *   -> updateQuantity()
 *
 * - DELETE /api/v1/cart/{movieId}
 *   -> removeFromCart()
 *
 * - DELETE /api/v1/cart
 *   -> clearCart()
 *
 * - POST   /api/v1/cart/checkout
 *   -> processCheckout()
 *
 * Response Style:
 * - Success responses return:
 *   {
 *     "success": true,
 *     "message": "...",
 *     "data": { ... }
 *   }
 *
 * - Failure responses return:
 *   {
 *     "success": false,
 *     "message": "..."
 *   }
 */
@Service
public class CartService {

    /**
     * Session key used to store and retrieve the cart.
     */
    private static final String CART_SESSION_KEY = "SHOPPING_CART";

    private final MovieRepository movieRepository;
    private final CustomerRepository customerRepository;
    private final SaleRepository saleRepository;
    private final CreditCardRepository creditCardRepository;

    /**
     * Creates CartService with required repositories.
     */
    public CartService(
            MovieRepository movieRepository,
            CustomerRepository customerRepository,
            SaleRepository saleRepository,
            CreditCardRepository creditCardRepository
    ) {
        this.movieRepository = movieRepository;
        this.customerRepository = customerRepository;
        this.saleRepository = saleRepository;
        this.creditCardRepository = creditCardRepository;
    }

    /**
     * Returns the current session cart.
     *
     * The stored cart only keeps movieId and quantity.
     * Before returning the response, the method enriches each cart item
     * with movie details such as title, year, director, and rating.
     */
    public ResponseEntity<?> getCart(HttpSession session) {
        List<Map<String, Object>> cart = getOrCreateCart(session);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", Map.of("cart", enrichCart(cart))
        ));
    }

    /**
     * Adds a movie to the session cart.
     *
     * If the movie already exists in the cart, its quantity is increased.
     * If it does not exist, a new cart row is created.
     */
    public ResponseEntity<?> addToCart(CartItem req, HttpSession session) {
        if (req == null || isBlank(req.getMovieId()) || req.getQuantity() == null || req.getQuantity() < 1) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "movieId is required and quantity must be >= 1"
            ));
        }

        String movieId = req.getMovieId().trim();
        int quantity = req.getQuantity();

        // Prevent adding a movie that does not exist in the database.
        if (!movieRepository.existsById(movieId)) {
            return ResponseEntity.status(404).body(Map.of(
                    "success", false,
                    "message", "Movie not found"
            ));
        }

        List<Map<String, Object>> cart = getOrCreateCart(session);
        boolean found = false;

        // If the movie is already in the cart, increase quantity.
        for (Map<String, Object> item : cart) {
            String existingMovieId = toStr(item.get("movieId"));

            if (existingMovieId != null && existingMovieId.equalsIgnoreCase(movieId)) {
                int oldQuantity = toInt(item.get("quantity"));
                item.put("quantity", oldQuantity + quantity);
                found = true;
                break;
            }
        }

        // If movie is not already in cart, add it as a new item.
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

    /**
     * Updates the quantity of an existing movie in the cart.
     */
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

    /**
     * Removes a movie from the cart using its movieId.
     */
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

    /**
     * Clears the entire cart from the current session.
     */
    public ResponseEntity<?> clearCart(HttpSession session) {
        session.removeAttribute(CART_SESSION_KEY);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Cart cleared"
        ));
    }

    /**
     * Processes checkout for the current session cart.
     *
     * Validation steps:
     * 1. Cart must not be empty.
     * 2. Checkout fields must be provided.
     * 3. Credit card must exactly match the creditcards table.
     * 4. Customer must match first name, last name, and ccid.
     * 5. Every movie in the cart must exist.
     *
     * If checkout succeeds:
     * - A sale is created for every movie copy.
     * - Example: quantity 3 creates 3 sale rows.
     * - The cart is cleared from the session.
     */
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
         * The expiration date is required, but it is only matched with the database.
         * The system does not check whether the card is expired in real life.
         */
        CreditCard creditCard = creditCardRepository
                .findByIdAndFirstNameIgnoreCaseAndLastNameIgnoreCaseAndExpiration(
                        req.getCardNumber().trim(),
                        req.getFirstName().trim(),
                        req.getLastName().trim(),
                        req.getExpirationDate()
                )
                .orElse(null);

        if (creditCard == null) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Credit card information is invalid"
            ));
        }

        Customer customer = customerRepository
                .findByFirstNameIgnoreCaseAndLastNameIgnoreCaseAndCcId(
                        req.getFirstName().trim(),
                        req.getLastName().trim(),
                        req.getCardNumber().trim()
                )
                .orElse(null);

        if (customer == null) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Customer information is invalid"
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

            /*
             * Create one sale row per movie copy.
             * For example, if quantity = 3, three sales records are inserted.
             */
            for (int i = 0; i < quantity; i++) {
                Sale sale = new Sale();
                sale.setCustomerId(customer.getId());
                sale.setMovieId(movieId);
                sale.setSaleDate(saleDate);

                Sale saved = saleRepository.save(sale);
                saleIds.add(saved.getId());
            }
        }

        // Checkout completed, so the session cart should be removed.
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

    /**
     * Gets the cart from session, or creates a new empty cart if none exists.
     */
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

    /**
     * Converts session cart data into frontend-ready cart rows.
     *
     * Session cart stores only:
     * - movieId
     * - quantity
     *
     * This method adds:
     * - title
     * - year
     * - director
     * - rating
     */
    private List<Map<String, Object>> enrichCart(List<Map<String, Object>> cart) {
        List<Map<String, Object>> result = new ArrayList<>();

        for (Map<String, Object> item : cart) {
            String movieId = toStr(item.get("movieId"));
            int quantity = toInt(item.get("quantity"));

            Movie movie = movieRepository.findById(movieId).orElse(null);

            // Skip invalid/stale cart entries if the movie no longer exists.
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

    /**
     * Checks if a string is null, empty, or only whitespace.
     */
    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    /**
     * Safely converts an object to a trimmed string.
     */
    private static String toStr(Object value) {
        return value == null ? null : String.valueOf(value).trim();
    }

    /**
     * Safely converts common object types to int.
     */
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