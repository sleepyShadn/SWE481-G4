package com.example.movie_web.service;

import com.example.movie_web.model.CartItem;
import com.example.movie_web.model.CheckoutRequest;
import com.example.movie_web.model.Sale;
import com.example.movie_web.repository.CustomerRepository;
import com.example.movie_web.repository.MovieRepository;
import com.example.movie_web.repository.SaleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpSession;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private SaleRepository saleRepository;

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CartService cartService;

    private MockHttpSession session;

    @BeforeEach
    void setUp() {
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
        // quantity stub omitted: addToCart short-circuits on blank movieId before reading quantity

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

        when(customerRepository.existsById(1)).thenReturn(true);
        when(movieRepository.existsById("tt0111161")).thenReturn(true);
        AtomicInteger idSeq = new AtomicInteger(500);
        when(saleRepository.saveAndFlush(any(Sale.class))).thenAnswer(invocation -> {
            Sale sale = invocation.getArgument(0);
            sale.setId(idSeq.incrementAndGet());
            return sale;
        });

        CheckoutRequest checkout = mock(CheckoutRequest.class);
        when(checkout.getFirstName()).thenReturn("Shahad");
        when(checkout.getLastName()).thenReturn("Test");
        when(checkout.getCardNumber()).thenReturn("4242424242424242");
        when(checkout.getExpirationDate()).thenReturn(LocalDate.of(2030, 12, 31));

        ResponseEntity<?> response = cartService.processCheckout(checkout, session);

        assertEquals(200, response.getStatusCode().value());

        Map<String, Object> body = castMap(response.getBody());
        assertEquals(true, body.get("success"));
        assertEquals("Checkout successful", body.get("message"));

        Map<String, Object> data = castMap(body.get("data"));
        assertEquals(1, data.get("customerId"));
        assertNotNull(data.get("saleDate"));

        @SuppressWarnings("unchecked")
        List<Integer> saleIds = (List<Integer>) data.get("saleIds");
        assertEquals(2, saleIds.size());
        assertEquals(501, saleIds.get(0));
        assertEquals(502, saleIds.get(1));

        verify(saleRepository, times(2)).saveAndFlush(any(Sale.class));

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
        verifyNoInteractions(saleRepository);
    }

    @Test
    void processCheckout_missingDefaultCustomer_returnsBadRequest() {
        CartItem req = mock(CartItem.class);
        when(req.getMovieId()).thenReturn("tt0111161");
        when(req.getQuantity()).thenReturn(1);
        cartService.addToCart(req, session);

        when(customerRepository.existsById(1)).thenReturn(false);

        CheckoutRequest checkout = mock(CheckoutRequest.class);
        when(checkout.getFirstName()).thenReturn("A");
        when(checkout.getLastName()).thenReturn("B");
        when(checkout.getCardNumber()).thenReturn("4111111111111111");
        when(checkout.getExpirationDate()).thenReturn(LocalDate.of(2030, 12, 31));

        ResponseEntity<?> response = cartService.processCheckout(checkout, session);

        assertEquals(400, response.getStatusCode().value());
        Map<String, Object> body = castMap(response.getBody());
        assertEquals(false, body.get("success"));
        assertTrue(String.valueOf(body.get("message")).contains("missing default customer"));
        verifyNoInteractions(saleRepository);
    }

    @Test
    void processCheckout_unknownMovie_returnsBadRequest() {
        CartItem req = mock(CartItem.class);
        when(req.getMovieId()).thenReturn("tt9999999");
        when(req.getQuantity()).thenReturn(1);
        cartService.addToCart(req, session);

        when(customerRepository.existsById(1)).thenReturn(true);
        when(movieRepository.existsById("tt9999999")).thenReturn(false);

        CheckoutRequest checkout = mock(CheckoutRequest.class);
        when(checkout.getFirstName()).thenReturn("A");
        when(checkout.getLastName()).thenReturn("B");
        when(checkout.getCardNumber()).thenReturn("4111111111111111");
        when(checkout.getExpirationDate()).thenReturn(LocalDate.of(2030, 12, 31));

        ResponseEntity<?> response = cartService.processCheckout(checkout, session);

        assertEquals(400, response.getStatusCode().value());
        Map<String, Object> body = castMap(response.getBody());
        assertEquals(false, body.get("success"));
        assertTrue(String.valueOf(body.get("message")).contains("Unknown movie in cart"));
        verifyNoInteractions(saleRepository);
    }

    @Test
    void processCheckout_expiredExpirationDate_returnsBadRequest() {
        CartItem reqItem = mock(CartItem.class);
        when(reqItem.getMovieId()).thenReturn("tt0111161");
        when(reqItem.getQuantity()).thenReturn(1);
        cartService.addToCart(reqItem, session);

        CheckoutRequest checkout = mock(CheckoutRequest.class);
        when(checkout.getFirstName()).thenReturn("A");
        when(checkout.getLastName()).thenReturn("B");
        when(checkout.getCardNumber()).thenReturn("4242424242424242");
        when(checkout.getExpirationDate()).thenReturn(LocalDate.of(2000, 1, 1));

        ResponseEntity<?> response = cartService.processCheckout(checkout, session);

        assertEquals(400, response.getStatusCode().value());
        Map<String, Object> body = castMap(response.getBody());
        assertEquals(false, body.get("success"));
        assertTrue(String.valueOf(body.get("message")).contains("Expiration date"));
        verifyNoInteractions(saleRepository);
    }

    @Test
    void processCheckout_invalidCardNumber_returnsBadRequest() {
        CartItem reqItem = mock(CartItem.class);
        when(reqItem.getMovieId()).thenReturn("tt0111161");
        when(reqItem.getQuantity()).thenReturn(1);
        cartService.addToCart(reqItem, session);

        CheckoutRequest checkout = mock(CheckoutRequest.class);
        when(checkout.getFirstName()).thenReturn("A");
        when(checkout.getLastName()).thenReturn("B");
        when(checkout.getCardNumber()).thenReturn("4242424242424241");
        when(checkout.getExpirationDate()).thenReturn(LocalDate.of(2030, 12, 31));

        ResponseEntity<?> response = cartService.processCheckout(checkout, session);

        assertEquals(400, response.getStatusCode().value());
        Map<String, Object> body = castMap(response.getBody());
        assertEquals(false, body.get("success"));
        assertTrue(String.valueOf(body.get("message")).contains("Invalid card number"));
        verifyNoInteractions(saleRepository);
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
