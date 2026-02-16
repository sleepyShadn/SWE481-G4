package com.example.movie_web.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.movie_web.models.CheckoutRequest;
import com.example.movie_web.service.CheckoutService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Tag(name = "Checkout", description = "Payment processing and sales recording")
@RestController
@RequestMapping("/api/checkout")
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
