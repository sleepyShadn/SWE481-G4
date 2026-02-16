package com.example.movie_web.service;

import com.example.movie_web.model.CheckoutRequest;
import com.example.movie_web.model.CheckoutSummary;
import com.example.movie_web.model.Sale;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * CheckoutService (MOCK version - no DB).
 *
 * Matches the same API contract as the DB version:
 * - POST /api/checkout
 * - GET  /api/checkout/confirmation/{saleId}
 *
 * Session cart format (same as before):
 * session.getAttribute("SHOPPING_CART") -> List<Map<String,Object>>
 * where each item contains: movieId, quantity
 *
 * TODO (Phase 3):
 * - Replace mock validation + mock sales storage with real DB queries.
 */
@Service
public class CheckoutService {

    private static final String CART_SESSION_KEY = "SHOPPING_CART";

    // ===== MOCK DATA =====

    // simple fake counter for sale ids
    private static final AtomicInteger SALE_ID_SEQ = new AtomicInteger(1000);

    // store generated sales so confirmation endpoint can return something
    private static final Map<Integer, Sale> SALES_STORE = new HashMap<>();

    // dummy card database: cardNumber -> (first,last,expDate)
    private static final List<MockCard> VALID_CARDS = List.of(
            new MockCard("1111-2222-3333-4444", "John", "Doe", LocalDate.of(2030, 12, 31), 1),
            new MockCard("5555-6666-7777-8888", "Sara", "Ali", LocalDate.of(2029, 6, 30), 2),
            new MockCard("9999-0000-1111-2222", "Adidas", "User", LocalDate.of(2031, 1, 31), 3)
    );

    @Transactional
    public ResponseEntity<?> processCheckout(CheckoutRequest req, HttpSession session) {

        Object cartObj = session.getAttribute(CART_SESSION_KEY);

        if (!(cartObj instanceof List<?> rawList) || rawList.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Cart is empty"));
        }

        // 1) Validate credit card using MOCK list
        MockCard card = findValidCard(req);
        if (card == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid credit card details (mock)"));
        }

        // 2) Mock "customerId" derived from card
        Integer customerId = card.customerId();

        LocalDate saleDate = LocalDate.now();
        List<Integer> saleIds = new ArrayList<>();

        // 3) Create mock sales (1 row per unit)
        for (Object itemObj : rawList) {
            if (!(itemObj instanceof Map<?, ?> m)) {
                return ResponseEntity.badRequest().body(Map.of(
                        "message", "Invalid cart item format in session"
                ));
            }

            String movieId = toStr(m.get("movieId"));
            Integer quantity = toInt(m.get("quantity"));

            if (movieId == null || movieId.isBlank() || quantity == null || quantity < 1) {
                return ResponseEntity.badRequest().body(Map.of(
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

                SALES_STORE.put(saleId, sale);
                saleIds.add(saleId);
            }
        }

        // 4) Clear cart (same behavior)
        session.removeAttribute(CART_SESSION_KEY);

        // 5) Return summary (same DTO)
        CheckoutSummary summary = new CheckoutSummary(
                "Payment successful (mock)",
                saleDate,
                customerId,
                saleIds
        );

        return ResponseEntity.ok(summary);
    }

    /**
     * Confirmation endpoint: returns sale from in-memory store.
     */
    public ResponseEntity<?> getConfirmation(Integer saleId) {
        if (saleId == null) return ResponseEntity.badRequest().body(Map.of("message", "saleId is required"));

        Sale sale = SALES_STORE.get(saleId);
        if (sale == null) return ResponseEntity.notFound().build();

        return ResponseEntity.ok(sale);
    }

    // ===== Helpers =====

    private MockCard findValidCard(CheckoutRequest req) {
        if (req == null) return null;

        String cardNum = safe(req.getCardNumber());
        String first = safe(req.getFirstName());
        String last = safe(req.getLastName());
        LocalDate exp = req.getExpirationDate();

        if (cardNum == null || first == null || last == null || exp == null) return null;

        for (MockCard c : VALID_CARDS) {
            boolean match =
                    c.cardNumber().equalsIgnoreCase(cardNum) &&
                    c.firstName().equalsIgnoreCase(first) &&
                    c.lastName().equalsIgnoreCase(last) &&
                    c.expiration().equals(exp);

            if (match) return c;
        }
        return null;
    }

    private static String safe(String s) {
        if (s == null) return null;
        String x = s.trim();
        return x.isEmpty() ? null : x;
    }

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

    // tiny internal record for mock card entries
    private record MockCard(
            String cardNumber,
            String firstName,
            String lastName,
            LocalDate expiration,
            Integer customerId
    ) {}
}
