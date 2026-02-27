package com.example.movie_web.controller;

import com.example.movie_web.model.CheckoutRequest;
import com.example.movie_web.service.CheckoutService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Checkout endpoints for the frontend.
 *
 * Base path: /api/checkout
 *
 * Purpose:
 * - Finalize the current user's shopping cart (stored in the current HTTP session).
 * - Create a sale/transaction record through the service layer and return confirmation data.
 *
 * Endpoints:
 * - POST /api/checkout
 *     Processes checkout using payment details + the current session cart.
 *
 * - GET /api/checkout/confirmation/{saleId}
 *     Returns a checkout confirmation view/model for a specific sale ID.
 *
 * Notes:
 * - Shopping cart is stored in the current login/session (HttpSession), not in the database.
 * - If the session is missing/expired or the cart is empty, the service should return a 400/404-style response.
 * - Payment info should be validated via @Valid (CheckoutRequest constraints).
 * - This controller delegates business logic and response formatting to CheckoutService.
 */
@RestController
@RequestMapping("/api/checkout")
public class CheckoutController {

    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    /**
     * Processes a checkout request for the current session cart.
     *
     * Request:
     *  POST /api/checkout
     *
     * Body (JSON):
     *  CheckoutRequest (validated) - typically includes:
     *   - firstName
     *   - lastName
     *   - cardNumber
     *   - expiration
     *   - securityCode
     *   - (any other required payment fields)
     *
     * Session:
     *  Uses HttpSession to read the shopping cart for the currently logged-in session.
     *
     * Success Response:
     *  - 200 OK (or 201 Created): returns checkout result (often includes saleId + summary).
     *
     * Error Responses (typical):
     *  - 400 Bad Request: invalid payment fields OR cart is empty OR required session data missing.
     *  - 401/403: user not allowed to checkout (depends on your security rules).
     *  - 500 Internal Server Error: unexpected failure during checkout processing.
     *
     * Notes:
     * - The service method returns ResponseEntity<?> to centralize status codes and body structure.
     */
    @PostMapping
    public ResponseEntity<?> processCheckout(@Valid @RequestBody CheckoutRequest req,
                                            HttpSession session) {

        // Example behavior:
        // - 200 OK + confirmation payload if checkout succeeds
        // - 400 if cart empty / session missing / validation business rule fails
        return checkoutService.processCheckout(req, session);
    }

    /**
     * Returns confirmation details for a completed checkout (sale).
     *
     * Request:
     *  GET /api/checkout/confirmation/{saleId}
     *
     * Path Variables:
     *  - saleId: Integer identifier of the created sale/transaction (example: 101)
     *
     * Success Response:
     *  - 200 OK: returns confirmation data (e.g., saleId, purchased items, totals, timestamp).
     *
     * Error Responses (typical):
     *  - 404 Not Found: saleId does not exist or is not accessible.
     *  - 401/403: user not allowed to view this confirmation (depends on your security rules).
     *
     * Notes:
     * - If you want to restrict confirmations to the same session/user that created the sale,
     *   enforce that in CheckoutService.
     */
    @GetMapping("/confirmation/{saleId}")
    public ResponseEntity<?> getConfirmation(@PathVariable Integer saleId) {

        // Example behavior:
        // - 200 OK + confirmation payload if sale exists
        // - 404 if not found
        return checkoutService.getConfirmation(saleId);
    }
}
