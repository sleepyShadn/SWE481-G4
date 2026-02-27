package com.example.movie_web.controller;

import com.example.movie_web.model.CartItem;
import com.example.movie_web.service.CartService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Shopping Cart endpoints for the frontend.
 *
 * Base path: /api/cart
 *
 * Purpose:
 * - Manage the user's shopping cart within the current HTTP session (no database storage).
 * - Support adding items, viewing the cart, and clearing the cart.
 *
 * Endpoints:
 * - POST /api/cart/add
 *     Adds (or updates) a movie item in the current session cart.
 *
 * - GET /api/cart
 *     Returns the current session cart content.
 *
 * - POST /api/cart/clear
 *     Clears all items from the current session cart.
 *
 * Notes:
 * - The cart is stored in HttpSession (server-side session), typically under a key like SHOPPING_CART.
 * - If the session expires, the cart is lost.
 * - Validation is applied using @Valid on CartItem (e.g., movieId not blank, quantity >= 1).
 * - This controller delegates business rules and response formatting to CartService.
 */
@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    /**
     * Adds a movie item to the cart stored in the current session.
     *
     * Request:
     *  POST /api/cart/add
     *
     * Body (JSON):
     *  { "movieId": "tt0111161", "quantity": 1 }
     *
     * Session:
     *  Uses HttpSession to read/write the cart (server-side session storage).
     *
     * Success Response (typical):
     *  - 200 OK: returns updated cart or a success message (depends on CartService implementation).
     *
     * Error Responses (typical):
     *  - 400 Bad Request: invalid request body (e.g., missing movieId, quantity < 1).
     *  - 404 Not Found: movieId does not exist (if CartService validates movie existence).
     *  - 401/403: user not allowed (depends on your security configuration).
     *
     * Notes:
     * - If the movie already exists in the cart, CartService may increase/replace the quantity.
     * - CartService decides the exact response shape (message vs full cart).
     */
    @PostMapping("/add")
    public ResponseEntity<?> addToCart(@Valid @RequestBody CartItem req, HttpSession session) {
        return cartService.addToCart(req, session);
    }

    /**
     * Returns the current cart for the active session.
     *
     * Request:
     *  GET /api/cart
     *
     * Success Response (typical):
     *  - 200 OK: returns the current cart (items + quantities), or an empty cart structure.
     *
     * Error Responses (typical):
     *  - 401/403: user not allowed (depends on your security configuration).
     *
     * Notes:
     * - If the session has no cart yet, CartService may return an empty list/object.
     */
    @GetMapping
    public ResponseEntity<?> getCart(HttpSession session) {
        return cartService.getCart(session);
    }

    /**
     * Clears (empties) the current session cart.
     *
     * Request:
     *  POST /api/cart/clear
     *
     * Success Response (typical):
     *  - 200 OK (or 204 No Content): indicates the cart was cleared successfully.
     *
     * Error Responses (typical):
     *  - 401/403: user not allowed (depends on your security configuration).
     *
     * Notes:
     * - Clearing removes all items from the cart stored in session.
     * - If no cart exists, CartService may treat this as a no-op success.
     */
    @PostMapping("/clear")
    public ResponseEntity<?> clear(HttpSession session) {
        return cartService.clearCart(session);
    }
}