package com.example.movie_web.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;

import com.example.movie_web.model.CartItem;
import com.example.movie_web.model.CheckoutRequest;

import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CartServiceTest {

    private CartService cartService;
    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        cartService = new CartService();
        session = new MockHttpSession();
    }

    @Test
    void getCart_newSession_returnsEmptyCart() {
        ResponseEntity<?> response = cartService.getCart(session);

        assertEquals(200, response.getStatusCode().value());

        Map<String, Object> body = castMap(response.getBody());
        assertEquals(true, body.get("success"));

        Map<String, Object> data = castMap(body.get("data"));
        List<Map<String, Object>> cart = castList(data.get("cart"));

        assertNotNull(cart);
        assertTrue(cart.isEmpty());
    }

    @Test
    void addToCart_validItem_addsMovieToSessionCart() {
        CartItem req = mock(CartItem.class);
        when(req.getMovieId()).thenReturn("tt0111161");
        when(req.getQuantity()).thenReturn(2);

        ResponseEntity<?> response = cartService.addToCart(req, session);

        assertEquals(200, response.getStatusCode().value());

        Map<String, Object> body = castMap(response.getBody());
        assertEquals(true, body.get("success"));
        assertEquals("Added to cart", body.get("message"));

        Map<String, Object> data = castMap(body.get("data"));
        List<Map<String, Object>> cart = castList(data.get("cart"));

        assertEquals(1, cart.size());
        assertEquals("tt0111161", cart.get(0).get("movieId"));
        assertEquals(2, cart.get(0).get("quantity"));
    }

    @Test
    void addToCart_sameMovieTwice_incrementsQuantity() {
        CartItem first = mock(CartItem.class);
        when(first.getMovieId()).thenReturn("tt0111161");
        when(first.getQuantity()).thenReturn(2);

        CartItem second = mock(CartItem.class);
        when(second.getMovieId()).thenReturn("tt0111161");
        when(second.getQuantity()).thenReturn(3);

        cartService.addToCart(first, session);
        ResponseEntity<?> response = cartService.addToCart(second, session);

        Map<String, Object> body = castMap(response.getBody());
        Map<String, Object> data = castMap(body.get("data"));
        List<Map<String, Object>> cart = castList(data.get("cart"));

        assertEquals(1, cart.size());
        assertEquals(5, cart.get(0).get("quantity"));
    }

    @Test
    void addToCart_invalidRequest_returnsBadRequest() {
        CartItem req = mock(CartItem.class);
        when(req.getMovieId()).thenReturn("");
        when(req.getQuantity()).thenReturn(0);

        ResponseEntity<?> response = cartService.addToCart(req, session);

        assertEquals(400, response.getStatusCode().value());

        Map<String, Object> body = castMap(response.getBody());
        assertEquals(false, body.get("success"));
        assertEquals("movieId is required and quantity must be >= 1", body.get("message"));
    }

    @Test
    void updateQuantity_existingMovie_updatesQuantity() {
        CartItem req = mock(CartItem.class);
        when(req.getMovieId()).thenReturn("tt0111161");
        when(req.getQuantity()).thenReturn(1);

        cartService.addToCart(req, session);
        ResponseEntity<?> response = cartService.updateQuantity("tt0111161", 4, session);

        assertEquals(200, response.getStatusCode().value());

        Map<String, Object> body = castMap(response.getBody());
        Map<String, Object> data = castMap(body.get("data"));
        List<Map<String, Object>> cart = castList(data.get("cart"));

        assertEquals(4, cart.get(0).get("quantity"));
    }

    @Test
    void updateQuantity_missingMovie_returnsNotFound() {
        ResponseEntity<?> response = cartService.updateQuantity("tt9999999", 2, session);

        assertEquals(404, response.getStatusCode().value());

        Map<String, Object> body = castMap(response.getBody());
        assertEquals(false, body.get("success"));
        assertEquals("Movie not found in cart", body.get("message"));
    }

    @Test
    void removeFromCart_existingMovie_removesIt() {
        CartItem req = mock(CartItem.class);
        when(req.getMovieId()).thenReturn("tt0111161");
        when(req.getQuantity()).thenReturn(1);

        cartService.addToCart(req, session);
        ResponseEntity<?> response = cartService.removeFromCart("tt0111161", session);

        assertEquals(200, response.getStatusCode().value());

        Map<String, Object> body = castMap(response.getBody());
        assertEquals(true, body.get("success"));
        assertEquals("Removed from cart", body.get("message"));

        Map<String, Object> data = castMap(body.get("data"));
        List<Map<String, Object>> cart = castList(data.get("cart"));
        assertTrue(cart.isEmpty());
    }

    @Test
    void clearCart_removesSessionCart() {
        CartItem req = mock(CartItem.class);
        when(req.getMovieId()).thenReturn("tt0111161");
        when(req.getQuantity()).thenReturn(1);

        cartService.addToCart(req, session);
        ResponseEntity<?> response = cartService.clearCart(session);

        assertEquals(200, response.getStatusCode().value());

        Map<String, Object> body = castMap(response.getBody());
        assertEquals(true, body.get("success"));
        assertEquals("Cart cleared", body.get("message"));

        assertNull(session.getAttribute("SHOPPING_CART"));
    }

    @Test
    void processCheckout_validRequest_returnsSuccessAndClearsCart() {
        CartItem req = mock(CartItem.class);
        when(req.getMovieId()).thenReturn("tt0111161");
        when(req.getQuantity()).thenReturn(2);
        cartService.addToCart(req, session);

        CheckoutRequest checkout = mock(CheckoutRequest.class);
        when(checkout.getFirstName()).thenReturn("Shahad");
        when(checkout.getLastName()).thenReturn("Test");
        when(checkout.getCardNumber()).thenReturn("1111-2222-3333-4444");
        when(checkout.getExpirationDate()).thenReturn(LocalDate.of(2030, 12, 31));

        ResponseEntity<?> response = cartService.processCheckout(checkout, session);

        assertEquals(200, response.getStatusCode().value());

        Map<String, Object> body = castMap(response.getBody());
        assertEquals(true, body.get("success"));
        assertEquals("Checkout successful (mock)", body.get("message"));

        Map<String, Object> data = castMap(body.get("data"));
        assertEquals(1, data.get("customerId"));
        assertNotNull(data.get("saleDate"));

        List<Integer> saleIds = (List<Integer>) data.get("saleIds");
        assertEquals(2, saleIds.size());

        assertNull(session.getAttribute("SHOPPING_CART"));
    }

    @Test
    void processCheckout_emptyCart_returnsBadRequest() {
        CheckoutRequest checkout = mock(CheckoutRequest.class);

        ResponseEntity<?> response = cartService.processCheckout(checkout, session);

        assertEquals(400, response.getStatusCode().value());

        Map<String, Object> body = castMap(response.getBody());
        assertEquals(false, body.get("success"));
        assertEquals("Cart is empty", body.get("message"));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> castMap(Object obj) {
        return (Map<String, Object>) obj;
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> castList(Object obj) {
        return (List<Map<String, Object>>) obj;
    }
}