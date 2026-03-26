package com.example.movie_web.service;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.movie_web.model.CartItem;
import com.example.movie_web.model.CheckoutRequest;
import com.example.movie_web.model.Sale;

import java.util.concurrent.atomic.AtomicInteger;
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
 * - This is a MOCK implementation used to demonstrate behavior and response format.
 * - In later phases you may:
 *   (1) validate movieId exists in DB
 *   (2) enforce stock rules, etc.
 *   (3) replace Map-based cart with a dedicated Cart model
 */
@Service
public class CartService {

    private static final String CART_SESSION_KEY = "SHOPPING_CART";
       private static final AtomicInteger SALE_ID_SEQ = new AtomicInteger(1000);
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
                "data", Map.of("cart", cart)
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
                "data", Map.of("cart", cart)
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
                "data", Map.of("cart", cart)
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
                "data", Map.of("cart", cart)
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
     * Behavior (Mock):
     * - Cart must not be empty.
     * - Required payment fields must exist (mock validation only).
     * - Generates mock saleIds (no DB insert yet).
     * - Clears the cart from session.
     *
     * Success (200):
     * {
     *   "success": true,
     *   "message": "Checkout successful (mock)",
     *   "data": {
     *     "saleDate": "2026-02-24",
     *     "customerId": 1,
     *     "saleIds": [1001,1002,...]
     *   }
     * }
     *
     * Error (400):
     * - Cart empty
     * - Missing required payment fields
     * - Invalid cart format in session
     */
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

        int customerId = 1;

        LocalDate saleDate = LocalDate.now();
        List<Integer> saleIds = new ArrayList<>();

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

            for (int i = 0; i < quantity; i++) {
                int saleId = SALE_ID_SEQ.incrementAndGet();
                Sale sale = new Sale();
                sale.setId(saleId);
                sale.setCustomerId(customerId);
                sale.setMovieId(movieId);
                sale.setSaleDate(saleDate);

                saleIds.add(saleId);
            }
        }

  
        session.removeAttribute(CART_SESSION_KEY);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Checkout successful (mock)",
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
}