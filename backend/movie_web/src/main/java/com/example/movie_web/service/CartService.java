package com.example.movie_web.service;

import com.example.movie_web.model.CartItem;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class CartService {

    private static final String CART_SESSION_KEY = "SHOPPING_CART";

    /**
     * Adds an item to the cart stored in HttpSession.
     * Cart format: List<Map<String,Object>> to match your CheckoutService logic.
     */
    public ResponseEntity<?> addToCart(CartItem req, HttpSession session) {

        if (req == null || req.getMovieId() == null || req.getMovieId().isBlank()
                || req.getQuantity() == null || req.getQuantity() < 1) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "movieId is required and quantity must be >= 1"
            ));
        }

        List<Map<String, Object>> cart = getOrCreateCart(session);

        cart.add(Map.of(
                "movieId", req.getMovieId().trim(),
                "quantity", req.getQuantity()
        ));

        session.setAttribute(CART_SESSION_KEY, cart);

        return ResponseEntity.ok(Map.of(
                "message", "Added to cart",
                "cart", cart
        ));
    }

    public ResponseEntity<?> getCart(HttpSession session) {
        List<Map<String, Object>> cart = getOrCreateCart(session);
        return ResponseEntity.ok(Map.of("cart", cart));
    }

    public ResponseEntity<?> clearCart(HttpSession session) {
        session.removeAttribute(CART_SESSION_KEY);
        return ResponseEntity.ok(Map.of("message", "Cart cleared"));
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> getOrCreateCart(HttpSession session) {
        Object obj = session.getAttribute(CART_SESSION_KEY);
        if (obj instanceof List<?> raw) {
            try {
                return (List<Map<String, Object>>) raw;
            } catch (ClassCastException e) {
                // if session has wrong format, reset it
                List<Map<String, Object>> fresh = new ArrayList<>();
                session.setAttribute(CART_SESSION_KEY, fresh);
                return fresh;
            }
        }
        List<Map<String, Object>> fresh = new ArrayList<>();
        session.setAttribute(CART_SESSION_KEY, fresh);
        return fresh;
    }
}
