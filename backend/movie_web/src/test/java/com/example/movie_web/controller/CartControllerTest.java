package com.example.movie_web.controller;

import com.example.movie_web.model.CartItem;
import com.example.movie_web.model.CheckoutRequest;
import com.example.movie_web.service.CartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpSession;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class CartControllerTest {

    private CartService cartService;
    private CartController controller;
    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        cartService = mock(CartService.class);
        controller = new CartController(cartService);
        session = new MockHttpSession();
    }

    @Test
    void view_delegatesToService() {
        ResponseEntity<Object> expected = ResponseEntity.ok(Map.of("success", true));

        doReturn(expected).when(cartService).getCart(session);

        ResponseEntity<?> response = controller.view(session);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(expected, response);
        verify(cartService).getCart(session);
    }

    @Test
    void add_delegatesToService() {
        CartItem req = mock(CartItem.class);
        ResponseEntity<Object> expected = ResponseEntity.ok(Map.of("success", true));

        doReturn(expected).when(cartService).addToCart(req, session);

        ResponseEntity<?> response = controller.add(req, session);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(expected, response);
        verify(cartService).addToCart(req, session);
    }

    @Test
    void update_delegatesToService() {
        CartController.UpdateQuantityRequest req = new CartController.UpdateQuantityRequest(3);
        ResponseEntity<Object> expected = ResponseEntity.ok(Map.of("success", true));

        doReturn(expected).when(cartService).updateQuantity("tt0111161", 3, session);

        ResponseEntity<?> response = controller.update("tt0111161", req, session);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(expected, response);
        verify(cartService).updateQuantity("tt0111161", 3, session);
    }

    @Test
    void delete_delegatesToService() {
        ResponseEntity<Object> expected = ResponseEntity.ok(Map.of("success", true));

        doReturn(expected).when(cartService).removeFromCart("tt0111161", session);

        ResponseEntity<?> response = controller.delete("tt0111161", session);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(expected, response);
        verify(cartService).removeFromCart("tt0111161", session);
    }

    @Test
    void clear_delegatesToService() {
        ResponseEntity<Object> expected = ResponseEntity.ok(Map.of("success", true));

        doReturn(expected).when(cartService).clearCart(session);

        ResponseEntity<?> response = controller.clear(session);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(expected, response);
        verify(cartService).clearCart(session);
    }

    @Test
    void checkout_delegatesToService() {
        CheckoutRequest req = mock(CheckoutRequest.class);
        ResponseEntity<Object> expected = ResponseEntity.ok(Map.of("success", true));

        doReturn(expected).when(cartService).processCheckout(req, session);

        ResponseEntity<?> response = controller.checkout(req, session);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(expected, response);
        verify(cartService).processCheckout(req, session);
    }
}