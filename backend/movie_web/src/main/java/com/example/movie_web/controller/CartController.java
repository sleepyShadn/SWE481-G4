package com.example.movie_web.controller;

import com.example.movie_web.model.CartItem;
import com.example.movie_web.model.CheckoutRequest;
import com.example.movie_web.service.CartService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Cart-related API (Session-based, no DB storage for cart)
 *
 * Base path: /api/v1/cart
 *
 * Endpoints:
 * - GET    /api/v1/cart                -> view cart
 * - POST   /api/v1/cart                -> add item (movieId, quantity)
 * - PUT    /api/v1/cart/{movieId}      -> update quantity for movieId
 * - DELETE /api/v1/cart/{movieId}      -> remove a movie from cart
 * - DELETE /api/v1/cart                -> clear cart
 * - POST   /api/v1/cart/checkout       -> checkout (payment + current session cart)
 *
 * Notes:
 * - Cart is stored in HttpSession (server-side session).
 * - If session expires, cart is lost.
 */
@RestController
@RequestMapping("/api/v1/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;

    }

    // GET /api/v1/cart
    @GetMapping
    public ResponseEntity<?> view(HttpSession session) {
        return cartService.getCart(session);
    }

    // POST /api/v1/cart
    @PostMapping
    public ResponseEntity<?> add(@Valid @RequestBody CartItem req, HttpSession session) {
        return cartService.addToCart(req, session);
    }

    // PUT /api/v1/cart/{movieId}
    // Body example: { "quantity": 3 }
    @PutMapping("/{movieId}")
    public ResponseEntity<?> update(@PathVariable String movieId,
                                    @RequestBody UpdateQuantityRequest req,
                                    HttpSession session) {
        return cartService.updateQuantity(movieId, req.quantity(), session);
    }

    // DELETE /api/v1/cart/{movieId}
    @DeleteMapping("/{movieId}")
    public ResponseEntity<?> delete(@PathVariable String movieId, HttpSession session) {
        return cartService.removeFromCart(movieId, session);
    }

    // DELETE /api/v1/cart
    @DeleteMapping
    public ResponseEntity<?> clear(HttpSession session) {
        return cartService.clearCart(session);
    }

    // POST /api/v1/cart/checkout
    @PostMapping("/checkout")
    public ResponseEntity<?> checkout(@Valid @RequestBody CheckoutRequest req,
                                      HttpSession session) {
        return cartService.processCheckout(req, session);
    }

    /**
     * Minimal request body for PUT quantity updates.
     * Example: { "quantity": 2 }
     */
    public record UpdateQuantityRequest(int quantity) {}
}