package com.example.movie_web.service;

import com.example.movie_web.model.Customer;
import com.example.movie_web.model.auth.LoginRequest;
import com.example.movie_web.model.auth.UserResponse;
import com.example.movie_web.repository.CreditCardRepository;
import com.example.movie_web.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AuthService.
 *
 * These tests match the Phase 6 server-side session authentication approach.
 *
 * Important:
 * - AuthService no longer depends on JwtService
 * - login returns UserResponse instead of AuthResponse
 * - me reads authentication data from HttpSession
 */
class AuthServiceTest {

    private CustomerRepository customerRepository;
    private CreditCardRepository creditCardRepository;
    private EncryptionService encryptionService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        customerRepository = mock(CustomerRepository.class);
        creditCardRepository = mock(CreditCardRepository.class);
        encryptionService = new EncryptionService();

        authService = new AuthService(
                customerRepository,
                creditCardRepository,
                encryptionService
        );
    }

    @Test
    void login_validCredentials_returnsUserResponse() {
        LoginRequest req = new LoginRequest();
        req.setEmail("test@demo.com");
        req.setPassword("1234");

        Customer customer = new Customer();
        customer.setEmail("test@demo.com");
        customer.setPassword("1234");

        when(customerRepository.findByEmailIgnoreCase("test@demo.com"))
                .thenReturn(Optional.of(customer));

        UserResponse response = authService.login(req);

        assertNotNull(response);
        assertEquals("test@demo.com", response.getEmail());
        assertEquals("USER", response.getRole());

        verify(customerRepository).findByEmailIgnoreCase("test@demo.com");
    }

    @Test
    void login_userNotFound_throwsRuntimeException() {
        LoginRequest req = new LoginRequest();
        req.setEmail("missing@demo.com");
        req.setPassword("1234");

        when(customerRepository.findByEmailIgnoreCase("missing@demo.com"))
                .thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> authService.login(req));

        assertEquals("Invalid email or password", ex.getMessage());
    }

    @Test
    void login_wrongPassword_throwsRuntimeException() {
        LoginRequest req = new LoginRequest();
        req.setEmail("test@demo.com");
        req.setPassword("wrongpass");

        Customer customer = new Customer();
        customer.setEmail("test@demo.com");
        customer.setPassword("1234");

        when(customerRepository.findByEmailIgnoreCase("test@demo.com"))
                .thenReturn(Optional.of(customer));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> authService.login(req));

        assertEquals("Invalid email or password", ex.getMessage());
    }

    @Test
    void me_authenticatedSession_returnsUserResponse() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("AUTH_USER", "test@demo.com");
        session.setAttribute("AUTH_ROLE", "USER");

        UserResponse response = authService.me(session);

        assertNotNull(response);
        assertEquals("test@demo.com", response.getEmail());
        assertEquals("USER", response.getRole());
    }

    @Test
    void me_authenticatedSessionWithoutRole_returnsUserResponseWithDefaultRole() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("AUTH_USER", "test@demo.com");

        UserResponse response = authService.me(session);

        assertNotNull(response);
        assertEquals("test@demo.com", response.getEmail());
        assertEquals("USER", response.getRole());
    }

    @Test
    void me_missingAuthenticatedUser_throwsRuntimeException() {
        MockHttpSession session = new MockHttpSession();

        RuntimeException ex = assertThrows(RuntimeException.class, () -> authService.me(session));

        assertEquals("Not authenticated", ex.getMessage());
    }
}