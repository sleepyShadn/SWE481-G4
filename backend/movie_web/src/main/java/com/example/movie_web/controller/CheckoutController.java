package com.example.movie_web.controller;

import com.example.movie_web.models.CheckoutRequest;
import com.example.movie_web.service.CheckoutService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Checkout", description = "Payment processing and sales recording")
@RestController
@RequestMapping("/api/checkout")
@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")
public class CheckoutController {

    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @Operation(summary = "Process Payment", description = "Validates credit card and records the sale.")
    @PostMapping
    public ResponseEntity<?> processCheckout(@Valid @RequestBody CheckoutRequest req,
                                             HttpSession session) {
        return checkoutService.processCheckout(req, session);
    }

    @Operation(summary = "Sale Confirmation", description = "Fetch sale record details by ID.")
    @GetMapping("/confirmation/{saleId}")
    public ResponseEntity<?> getConfirmation(@PathVariable Integer saleId) {
        return checkoutService.getConfirmation(saleId);
    }
}
