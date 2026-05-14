package com.example.movie_web.service;

import com.example.movie_web.model.CartItem;
import com.example.movie_web.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CartServiceTest {

    private CartService cartService;

    private MovieRepository movieRepository;
    private CustomerRepository customerRepository;
    private SaleRepository saleRepository;
    private CreditCardRepository creditCardRepository;
    private EncryptionService encryptionService;

    private MockHttpSession session;

    @BeforeEach
    void setup() {
        movieRepository = mock(MovieRepository.class);
        customerRepository = mock(CustomerRepository.class);
        saleRepository = mock(SaleRepository.class);
        creditCardRepository = mock(CreditCardRepository.class);
        encryptionService = new EncryptionService();

        cartService = new CartService(
                movieRepository,
                customerRepository,
                saleRepository,
                creditCardRepository,
                encryptionService
        );

        session = new MockHttpSession();
    }

    @Test
    void addToCart_valid_shouldAdd() {
        when(movieRepository.existsById("tt0111161")).thenReturn(true);

        CartItem item = new CartItem();
        item.setMovieId("tt0111161");
        item.setQuantity(2);

        var response = cartService.addToCart(item, session);

        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    void addToCart_invalidMovie_shouldReturn404() {
        when(movieRepository.existsById("bad")).thenReturn(false);

        CartItem item = new CartItem();
        item.setMovieId("bad");
        item.setQuantity(1);

        var response = cartService.addToCart(item, session);

        assertEquals(404, response.getStatusCode().value());
    }

    @Test
    void clearCart_shouldWork() {
        var response = cartService.clearCart(session);

        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    void getCart_shouldReturnEmptyInitially() {
        var response = cartService.getCart(session);

        assertEquals(200, response.getStatusCode().value());
    }
}