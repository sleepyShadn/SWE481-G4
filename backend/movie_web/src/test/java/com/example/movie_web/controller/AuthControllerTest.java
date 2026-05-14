package com.example.movie_web.controller;

import com.example.movie_web.model.auth.LoginRequest;
import com.example.movie_web.model.auth.UserResponse;
import com.example.movie_web.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpSession;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
/**
 * Unit tests for AuthController.
 *
 * These tests verify that the AuthController correctly interacts with the AuthService and manages the HttpSession.
 *
 * Important:
 * - No JWT token is returned from login
 * - No Authorization header is used for logout
 * - The backend stores authenticated user data in HttpSession
 */
class AuthControllerTest {

    private AuthService authService;
    private AuthController controller;
    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        authService = mock(AuthService.class);
        controller = new AuthController(authService);
        session = new MockHttpSession();
    }

    @Test
    void login_validCredentials_returnsOkResponseAndStoresUserInSession() {
        LoginRequest req = mock(LoginRequest.class);
        UserResponse userResponse = new UserResponse("test@demo.com", "USER");

        when(authService.login(req)).thenReturn(userResponse);

        ResponseEntity<UserResponse> response = controller.login(req, session);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals("test@demo.com", response.getBody().getEmail());
        assertEquals("USER", response.getBody().getRole());

        assertEquals("test@demo.com", session.getAttribute("AUTH_USER"));
        assertEquals("USER", session.getAttribute("AUTH_ROLE"));

        verify(authService).login(req);
    }

    @Test
    void logout_invalidatesSessionAndReturnsNoContent() {
        session.setAttribute("AUTH_USER", "test@demo.com");
        session.setAttribute("AUTH_ROLE", "USER");

        ResponseEntity<Void> response = controller.logout(session);

        assertEquals(204, response.getStatusCode().value());
        assertNull(response.getBody());
        assertTrue(session.isInvalid());
    }

    @Test
    void me_returnsAuthenticatedUserFromSession() {
        UserResponse userResponse = new UserResponse("test@demo.com", "USER");

        when(authService.me(session)).thenReturn(userResponse);

        ResponseEntity<UserResponse> response = controller.me(session);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals("test@demo.com", response.getBody().getEmail());
        assertEquals("USER", response.getBody().getRole());

        verify(authService).me(session);
    }
}