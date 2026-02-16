package com.example.movie_web.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.movie_web.models.CheckoutRequest;
import com.example.movie_web.models.CheckoutSummary;
import com.example.movie_web.models.Sale;

import jakarta.servlet.http.HttpSession;

@Service
public class CheckoutService {

    private static final String CART_SESSION_KEY = "SHOPPING_CART";

    private final JdbcClient jdbcClient;

    public CheckoutService(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Transactional
    public ResponseEntity<?> processCheckout(CheckoutRequest req, HttpSession session) {

        Object cartObj = session.getAttribute(CART_SESSION_KEY);

        if (!(cartObj instanceof List<?> rawList) || rawList.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Cart is empty"));
        }

        // 1) Validate credit card
        Integer count = jdbcClient.sql("""
                SELECT COUNT(*) FROM creditcards
                WHERE id = ? AND firstName = ? AND lastName = ? AND expiration = ?
                """)
                .params(req.getCardNumber(), req.getFirstName(), req.getLastName(), req.getExpirationDate())
                .query(Integer.class)
                .single();

        boolean cardValid = (count != null && count > 0);
        if (!cardValid) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid credit card details"));
        }

        // 2) Find customerId (customers.ccId references creditcards.id)
        Integer customerId = jdbcClient.sql("""
                SELECT id FROM customers
                WHERE ccId = ? AND firstName = ? AND lastName = ?
                """)
                .params(req.getCardNumber(), req.getFirstName(), req.getLastName())
                .query(Integer.class)
                .optional()
                .orElse(null);

        if (customerId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Customer not found for this credit card"));
        }

        LocalDate saleDate = LocalDate.now();
        List<Integer> saleIds = new ArrayList<>();

        // 3) Insert into sales (1 row per unit)
        for (Object itemObj : rawList) {
            if (!(itemObj instanceof Map<?, ?> m)) {
                return ResponseEntity.badRequest().body(Map.of(
                        "message", "Invalid cart item format in session"
                ));
            }

            String movieId = toStr(m.get("movieId"));   // VARCHAR(10)
            Integer quantity = toInt(m.get("quantity"));

            if (movieId == null || movieId.isBlank() || quantity == null || quantity < 1) {
                return ResponseEntity.badRequest().body(Map.of(
                        "message", "Cart item must contain movieId and quantity >= 1"
                ));
            }

            for (int i = 0; i < quantity; i++) {
                Integer generatedId = jdbcClient.sql("""
                                INSERT INTO sales (customerId, movieId, saleDate)
                                VALUES (?, ?, ?)
                                RETURNING id
                                """)
                        .params(customerId, movieId, saleDate)
                        .query(Integer.class)
                        .single();

                saleIds.add(generatedId);
            }
        }

        // 4) Clear cart
        session.removeAttribute(CART_SESSION_KEY);

        // 5) Return summary
        CheckoutSummary summary = new CheckoutSummary(
                "Payment successful",
                saleDate,
                customerId,
                saleIds
        );

        return ResponseEntity.ok(summary);
    }

    public ResponseEntity<?> getConfirmation(Integer saleId) {

        var saleOpt = jdbcClient.sql("""
                SELECT id, customerId, movieId, saleDate
                FROM sales
                WHERE id = ?
                """)
                .param(saleId)
                .query((rs, rowNum) -> {
                    Sale s = new Sale();
                    s.setId(rs.getInt("id"));
                    s.setCustomerId(rs.getInt("customerId"));
                    s.setMovieId(rs.getString("movieId"));
                    s.setSaleDate(rs.getDate("saleDate").toLocalDate());
                    return s;
                })
                .optional();

        return saleOpt.<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // ===== Helpers =====
    private static Integer toInt(Object v) {
        if (v == null) return null;
        if (v instanceof Integer i) return i;
        if (v instanceof Long l) return Math.toIntExact(l);
        if (v instanceof String s) {
            try { return Integer.parseInt(s.trim()); }
            catch (NumberFormatException e) { return null; }
        }
        return null;
    }

    private static String toStr(Object v) {
        if (v == null) return null;
        return String.valueOf(v).trim();
    }
}
