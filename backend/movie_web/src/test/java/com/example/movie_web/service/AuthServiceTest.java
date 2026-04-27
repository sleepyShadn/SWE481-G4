package com.example.movie_web.service;

import com.example.movie_web.model.Customer;
import com.example.movie_web.model.auth.AuthResponse;
import com.example.movie_web.model.auth.LoginRequest;
import com.example.movie_web.model.auth.UserResponse;
import com.example.movie_web.repository.CreditCardRepository;
import com.example.movie_web.repository.CustomerRepository;
import com.example.movie_web.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    private JwtService jwtService;
    private CustomerRepository customerRepository;
    private CreditCardRepository creditCardRepository;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        jwtService = mock(JwtService.class);
        customerRepository = mock(CustomerRepository.class);
        creditCardRepository = mock(CreditCardRepository.class);

        authService = new AuthService(
                jwtService,
                customerRepository,
                creditCardRepository
        );
    }

    @Test
    void login_validCredentials_returnsAuthResponse() {
        LoginRequest req = new LoginRequest();
        req.setEmail("test@demo.com");
        req.setPassword("1234");

        Customer customer = new Customer();
        customer.setEmail("test@demo.com");
        customer.setPassword("1234");

        when(customerRepository.findByEmailIgnoreCase("test@demo.com"))
                .thenReturn(Optional.of(customer));
        when(jwtService.generateToken("test@demo.com", "USER"))
                .thenReturn("mock-jwt-token");
        when(jwtService.expiresInSeconds()).thenReturn(3600);

        AuthResponse response = authService.login(req);

        assertNotNull(response);
        assertEquals("mock-jwt-token", response.getToken());
        assertEquals("Bearer", response.getType());
        assertEquals(3600, response.getExpiresIn());

        UserResponse user = response.getUser();
        assertNotNull(user);
        assertEquals("test@demo.com", user.getEmail());
        assertEquals("USER", user.getRole());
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
    void me_authenticatedUser_returnsUserResponse() {
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(
                        "test@demo.com",
                        null,
                        List.of(new SimpleGrantedAuthority("USER"))
                );

        UserResponse response = authService.me(auth);

        assertNotNull(response);
        assertEquals("test@demo.com", response.getEmail());
        assertEquals("USER", response.getRole());
    }

    @Test
    void me_nullAuthentication_throwsRuntimeException() {
        RuntimeException ex = assertThrows(RuntimeException.class, () -> authService.me(null));
        assertEquals("Not authenticated", ex.getMessage());
    }

    @Test
    void logout_nullHeader_doesNothing() {
        assertDoesNotThrow(() -> authService.logout(null));
    }

    @Test
    void logout_blankHeader_doesNothing() {
        assertDoesNotThrow(() -> authService.logout("   "));
    }

    @Test
    void logout_validBearerHeader_doesNothing() {
        assertDoesNotThrow(() -> authService.logout("Bearer mock-token"));
    }

    @Test
    void logout_invalidHeader_throwsRuntimeException() {
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> authService.logout("Basic abc123"));

        assertEquals("Invalid Authorization header", ex.getMessage());
    }
}