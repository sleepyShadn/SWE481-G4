package com.example.movie_web.service;

import jakarta.servlet.http.HttpSession;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.movie_web.model.CartItem;
import com.example.movie_web.model.CheckoutRequest;
import com.example.movie_web.model.Movie;
import com.example.movie_web.model.Sale;
import com.example.movie_web.repository.CustomerRepository;
import com.example.movie_web.repository.MovieRepository;
import com.example.movie_web.repository.SaleRepository;

import java.time.LocalDate;
import java.util.*;


/**
 * CartService.
 *
 * Purpose:
 * - Manage the user's shopping cart stored in the current HTTP session (no DB storage).
 * - Provide predictable responses that match the API contract used by the frontend/tests.
 *
 * Storage:
 * - HttpSession key: "SHOPPING_CART"
 * - Value format: List<Map<String,Object>>
 *   Each item: { "movieId": String, "quantity": Integer }
 *
 * API Mapping (via CartController):
 * - GET    /api/v1/cart                -> getCart(session)
 * - POST   /api/v1/cart                -> addToCart(req, session)
 * - PUT    /api/v1/cart/{movieId}      -> updateQuantity(movieId, quantity, session)
 * - DELETE /api/v1/cart/{movieId}      -> removeFromCart(movieId, session)
 * - DELETE /api/v1/cart                -> clearCart(session)
 * - POST   /api/v1/cart/checkout       -> checkout(req, session)
 * Response Style:
 * - success: boolean
 * - message: string
 * - data: object
 *
 * Notes:
 * - Cart lines remain session-based.
 * - Checkout persists one {@link Sale} row per purchased unit and returns database-generated ids.
 */
@Service
public class CartService {

    private static final String CART_SESSION_KEY = "SHOPPING_CART";

    /**
     * Default purchaser for checkout until checkout is wired to the authenticated user.
     * Must exist in {@code customers} (FK from {@code sales}).
     */
    private static final int DEFAULT_CHECKOUT_CUSTOMER_ID = 1;

    private final SaleRepository saleRepository;
    private final MovieRepository movieRepository;
    private final CustomerRepository customerRepository;

    public CartService(
            SaleRepository saleRepository,
            MovieRepository movieRepository,
            CustomerRepository customerRepository) {
        this.saleRepository = saleRepository;
        this.movieRepository = movieRepository;
        this.customerRepository = customerRepository;
    }
    /**
     * Add a movie to the cart.
     *
     * Controller API:
     *  POST /api/v1/cart
     *
     * Request Body (JSON):
     *  { "movieId": "tt0111161", "quantity": 2 }
     *
     * Behavior (Mock):
     * - If movieId already exists, increase its quantity.
     * - Otherwise add a new entry.
     *
     * Success Response (200):
     * {
     *   "success": true,
     *   "message": "Added to cart",
     *   "data": {
     *     "cart": [
     *       { "movieId": "tt0111161", "quantity": 2 }
     *     ]
     *   }
     * }
     *
     * Error Response (400):
     * {
     *   "success": false,
     *   "message": "movieId is required and quantity must be >= 1"
     * }
     */
    public ResponseEntity<?> addToCart(CartItem req, HttpSession session) {
        if (req == null || isBlank(req.getMovieId()) || req.getQuantity() == null || req.getQuantity() < 1) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "movieId is required and quantity must be >= 1"
            ));
        }

        String movieId = req.getMovieId().trim();
        int qty = req.getQuantity();

        List<Map<String, Object>> cart = getOrCreateCart(session);

        boolean found = false;
        for (Map<String, Object> item : cart) {
            String existingId = toStr(item.get("movieId"));
            Integer existingQty = toInt(item.get("quantity"));
            if (existingId != null && existingId.equalsIgnoreCase(movieId)) {
                item.put("quantity", (existingQty == null ? 0 : existingQty) + qty);
                found = true;
                break;
            }
        }

        if (!found) {
            Map<String, Object> newItem = new HashMap<>();
            newItem.put("movieId", movieId);
            newItem.put("quantity", qty);
            cart.add(newItem);
        }

        session.setAttribute(CART_SESSION_KEY, cart);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Added to cart",
                "data", Map.of("cart", cartWithTitlesForJson(cart))
        ));
    }

    /**
     * Get the current session cart.
     *
     * Controller API:
     *  GET /api/v1/cart
     *
     * Success Response (200):
     * {
     *   "success": true,
     *   "data": {
     *     "cart": [ ... ]
     *   }
     * }
     */
    public ResponseEntity<?> getCart(HttpSession session) {
        List<Map<String, Object>> cart = getOrCreateCart(session);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", Map.of("cart", cartWithTitlesForJson(cart))
        ));
    }

    /**
     * Update quantity for a specific movie.
     *
     * Controller API:
     *  PUT /api/v1/cart/{movieId}
     *
     * Request Body (JSON):
     *  { "quantity": 3 }
     *
     * Behavior (Mock):
     * - Updates quantity if movie exists in cart.
     * - If movie not found -> 404-style response (we use 400/404 depending on your preference).
     *
     * Success Response (200):
     * {
     *   "success": true,
     *   "message": "Quantity updated",
     *   "data": { "cart": [...] }
     * }
     *
     * Error Response (400):
     * {
     *   "success": false,
     *   "message": "quantity must be >= 1"
     * }
     *
     * Error Response (404):
     * {
     *   "success": false,
     *   "message": "Movie not found in cart"
     * }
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
            String existingId = toStr(item.get("movieId"));
            if (existingId != null && existingId.equalsIgnoreCase(movieId.trim())) {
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
                "data", Map.of("cart", cartWithTitlesForJson(cart))
        ));
    }

    /**
     * Remove a specific movie from the cart.
     *
     * Controller API:
     *  DELETE /api/v1/cart/{movieId}
     *
     * Success Response (200):
     * {
     *   "success": true,
     *   "message": "Removed from cart",
     *   "data": { "cart": [...] }
     * }
     *
     * Error Response (404):
     * {
     *   "success": false,
     *   "message": "Movie not found in cart"
     * }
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
            String existingId = toStr(item.get("movieId"));
            return existingId != null && existingId.equalsIgnoreCase(movieId.trim());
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
                "data", Map.of("cart", cartWithTitlesForJson(cart))
        ));
    }

    /**
     * Clear the current cart.
     *
     * Controller API:
     *  DELETE /api/v1/cart
     *
     * Success Response (200):
     * {
     *   "success": true,
     *   "message": "Cart cleared"
     * }
     */
    public ResponseEntity<?> clearCart(HttpSession session) {
        session.removeAttribute(CART_SESSION_KEY);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Cart cleared"
        ));
    }
    /**
     * POST /api/v1/cart/checkout
     *
     * Body (JSON) - example:
     * {
     *   "firstName": "John",
     *   "lastName": "Doe",
     *   "cardNumber": "1111-2222-3333-4444",
     *   "expirationDate": "2030-12-31"
     * }
     *
     * Behavior:
     * - Cart must not be empty; each line must reference a movie that exists in {@code movies}.
     * - Default {@code customerId} is {@code 1} ({@link #DEFAULT_CHECKOUT_CUSTOMER_ID}); that row must exist.
     * - Inserts one {@code sales} row per purchased unit (transactional); {@code saleIds} are DB ids.
     * - Clears the session cart only after inserts succeed.
     */
    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<?> processCheckout(CheckoutRequest req, HttpSession session) {

        Object cartObj = session.getAttribute(CART_SESSION_KEY);

        if (!(cartObj instanceof List<?> rawList) || rawList.isEmpty()) {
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
                    "message", "Missing required payment fields"
            ));
        }

        LocalDate expiration = req.getExpirationDate();
        if (expiration.isBefore(LocalDate.now())) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Expiration date must be today or in the future."
            ));
        }

        if (!isValidCardNumber(req.getCardNumber())) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Invalid card number."
            ));
        }

        if (!customerRepository.existsById(DEFAULT_CHECKOUT_CUSTOMER_ID)) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Checkout is not available: missing default customer record (id="
                            + DEFAULT_CHECKOUT_CUSTOMER_ID + ")"
            ));
        }

        int customerId = DEFAULT_CHECKOUT_CUSTOMER_ID;
        LocalDate saleDate = LocalDate.now();
        List<Integer> saleIds = new ArrayList<>();

        try {
            for (Object itemObj : rawList) {
                if (!(itemObj instanceof Map<?, ?> m)) {
                    return ResponseEntity.badRequest().body(Map.of(
                            "success", false,
                            "message", "Invalid cart format in session"
                    ));
                }

                String movieId = toStr(m.get("movieId"));
                Integer quantity = toInt(m.get("quantity"));

                if (isBlank(movieId) || quantity == null || quantity < 1) {
                    return ResponseEntity.badRequest().body(Map.of(
                            "success", false,
                            "message", "Cart item must contain movieId and quantity >= 1"
                    ));
                }

                if (!movieRepository.existsById(movieId)) {
                    return ResponseEntity.badRequest().body(Map.of(
                            "success", false,
                            "message", "Unknown movie in cart: " + movieId
                    ));
                }

                for (int i = 0; i < quantity; i++) {
                    Sale sale = new Sale();
                    sale.setCustomerId(customerId);
                    sale.setMovieId(movieId);
                    sale.setSaleDate(saleDate);
                    saleRepository.saveAndFlush(sale);
                    saleIds.add(sale.getId());
                }
            }
        } catch (DataIntegrityViolationException ex) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Checkout could not be completed (database constraint violation)"
            ));
        }

        session.removeAttribute(CART_SESSION_KEY);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Checkout successful",
                "data", Map.of(
                        "saleDate", saleDate,
                        "customerId", customerId,
                        "saleIds", saleIds
                )
        ));
    }
    // -----------------------
    // Session helpers
    // -----------------------

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> getOrCreateCart(HttpSession session) {
        Object obj = session.getAttribute(CART_SESSION_KEY);
        if (obj instanceof List<?> raw) {
            try {
                return (List<Map<String, Object>>) raw;
            } catch (ClassCastException e) {
                List<Map<String, Object>> fresh = new ArrayList<>();
                session.setAttribute(CART_SESSION_KEY, fresh);
                return fresh;
            }
        }
        List<Map<String, Object>> fresh = new ArrayList<>();
        session.setAttribute(CART_SESSION_KEY, fresh);
        return fresh;
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static String toStr(Object v) {
        return v == null ? null : String.valueOf(v).trim();
    }

    private static Integer toInt(Object v) {
        if (v == null) return null;
        if (v instanceof Integer i) return i;
        if (v instanceof Long l) return Math.toIntExact(l);
        if (v instanceof String s) {
            try { return Integer.parseInt(s.trim()); } catch (Exception ignored) {}
        }
        return null;
    }

    /**
     * Builds cart JSON for the client: session rows only store movieId + quantity;
     * title is resolved from {@link MovieRepository} for display on cart/checkout pages.
     */
    private List<Map<String, Object>> cartWithTitlesForJson(List<Map<String, Object>> cart) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> item : cart) {
            Map<String, Object> row = new LinkedHashMap<>();
            String movieId = toStr(item.get("movieId"));
            row.put("movieId", movieId);
            row.put("quantity", item.get("quantity"));
            String title = isBlank(movieId) ? "" : movieRepository.findById(movieId).map(Movie::getTitle).orElse(movieId);
            row.put("title", title);
            out.add(row);
        }
        return out;
    }

    private static String normalizeCardDigits(String raw) {
        if (raw == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c >= '0' && c <= '9') {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static boolean luhnValid(String digits) {
        int sum = 0;
        boolean alternate = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int n = digits.charAt(i) - '0';
            if (n < 0 || n > 9) {
                return false;
            }
            if (alternate) {
                n *= 2;
                if (n > 9) {
                    n -= 9;
                }
            }
            sum += n;
            alternate = !alternate;
        }
        return sum % 10 == 0;
    }

    private static boolean isValidCardNumber(String raw) {
        String d = normalizeCardDigits(raw);
        return d.length() >= 13 && d.length() <= 19 && luhnValid(d);
    }
}