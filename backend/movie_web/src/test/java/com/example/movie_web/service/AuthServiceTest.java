package com.example.movie_web.service;

import com.example.movie_web.model.auth.AuthResponse;
import com.example.movie_web.model.auth.LoginRequest;
import com.example.movie_web.model.auth.UserResponse;
import com.example.movie_web.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    private JwtService jwtService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        jwtService = mock(JwtService.class);
        authService = new AuthService(jwtService);
    }

    @Test
    void login_validCredentials_returnsAuthResponse() {
        LoginRequest req = mock(LoginRequest.class);
        when(req.getEmail()).thenReturn("admin@demo.com");
        when(req.getPassword()).thenReturn("admin123");

        when(jwtService.generateToken("admin@demo.com", "USER")).thenReturn("mock-jwt-token");
        when(jwtService.expiresInSeconds()).thenReturn(3600);

        AuthResponse response = authService.login(req);

        assertNotNull(response);
        assertEquals("mock-jwt-token", response.getToken());
        assertEquals("Bearer", response.getType());
        assertEquals(3600L, response.getExpiresIn());

        UserResponse user = response.getUser();
        assertNotNull(user);
        assertEquals("admin@demo.com", user.getEmail());
        assertEquals("USER", user.getRole());

        verify(jwtService).generateToken("admin@demo.com", "USER");
        verify(jwtService).expiresInSeconds();
    }

    @Test
    void login_invalidCredentials_throwsRuntimeException() {
        LoginRequest req = mock(LoginRequest.class);
        when(req.getEmail()).thenReturn("wrong@demo.com");
        when(req.getPassword()).thenReturn("wrongpass");

        RuntimeException ex = assertThrows(RuntimeException.class, () -> authService.login(req));
        assertEquals("Invalid credentials", ex.getMessage());

        verify(jwtService, never()).generateToken(anyString(), anyString());
    }

    @Test
    void me_authenticatedUser_returnsUserResponse() {
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(
                        "admin@demo.com",
                        null,
                        List.of(new SimpleGrantedAuthority("USER"))
                );

        UserResponse response = authService.me(auth);

        assertNotNull(response);
        assertEquals("admin@demo.com", response.getEmail());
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