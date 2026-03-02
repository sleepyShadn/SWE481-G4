package com.example.movie_web.controller;

import com.example.movie_web.model.auth.AuthResponse;
import com.example.movie_web.model.auth.LoginRequest;
import com.example.movie_web.model.auth.UserResponse;
import com.example.movie_web.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthControllerTest {

    private AuthService authService;
    private AuthController controller;

    @BeforeEach
    void setUp() {
        authService = mock(AuthService.class);
        controller = new AuthController(authService);
    }

    @Test
    void login_returnsOkResponse() {
        LoginRequest req = mock(LoginRequest.class);
        AuthResponse authResponse = new AuthResponse(
                "mock-token",
                "Bearer",
                3600,
                new UserResponse("admin@demo.com", "USER")
        );

        when(authService.login(req)).thenReturn(authResponse);

        ResponseEntity<AuthResponse> response = controller.login(req);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals("mock-token", response.getBody().getToken());
    }

    @Test
    void logout_returnsNoContent_andDelegatesToService() {
        ResponseEntity<Void> response = controller.logout("Bearer mock-token");

        assertEquals(204, response.getStatusCode().value());
        assertNull(response.getBody());
        verify(authService).logout("Bearer mock-token");
    }

    @Test
    void logout_withoutAuthorizationHeader_returnsNoContent_andDelegatesToService() {
        ResponseEntity<Void> response = controller.logout(null);

        assertEquals(204, response.getStatusCode().value());
        assertNull(response.getBody());
        verify(authService).logout(null);
    }

    @Test
    void me_returnsAuthenticatedUser() {
        Authentication authentication = mock(Authentication.class);
        UserResponse userResponse = new UserResponse("admin@demo.com", "USER");

        when(authService.me(authentication)).thenReturn(userResponse);

        ResponseEntity<UserResponse> response = controller.me(authentication);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals("admin@demo.com", response.getBody().getEmail());
        assertEquals("USER", response.getBody().getRole());
    }
}