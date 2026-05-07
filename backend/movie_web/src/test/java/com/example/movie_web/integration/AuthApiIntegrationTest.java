package com.example.movie_web.integration;

import com.example.movie_web.model.auth.LoginRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for authentication API endpoints.
 *
 * These tests match the Phase 6 authentication requirement:
 * - Use server-side sessions
 * - Do not return JWT tokens
 * - Do not use Authorization Bearer headers
 * - Do not store authentication tokens in localStorage
 *
 * The backend creates a server-side session after successful login and stores
 * the authenticated user's email and role inside HttpSession.
 */
@SpringBootTest
@AutoConfigureMockMvc
class AuthApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Verifies that valid login credentials return 200 OK and create
     * a server-side session.
     *
     * Important:
     * - The response should contain email and role directly
     * - The response should NOT contain a token
     * - The backend session should contain AUTH_USER and AUTH_ROLE
     */
    @Test
    void login_validCredentials_returns200AndCreatesServerSideSession() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail("test@demo.com");
        req.setPassword("1234");

        var result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@demo.com"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.token").doesNotExist())
                .andReturn();

        HttpSession session = result.getRequest().getSession(false);

        assertNotNull(session);
        assertEquals("test@demo.com", session.getAttribute("AUTH_USER"));
        assertEquals("USER", session.getAttribute("AUTH_ROLE"));
    }

    /**
     * Verifies that invalid login credentials are rejected.
     */
    @Test
    void login_invalidCredentials_returns401() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail("wrong@demo.com");
        req.setPassword("wrong");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    /**
     * Verifies that /auth/me returns the authenticated user when
     * a valid server-side session exists.
     */
    @Test
    void me_withValidSession_returnsAuthenticatedUser() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("AUTH_USER", "test@demo.com");
        session.setAttribute("AUTH_ROLE", "USER");

        mockMvc.perform(get("/api/v1/auth/me")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@demo.com"))
                .andExpect(jsonPath("$.role").value("USER"));
    }

    /**
     * Verifies that /auth/me rejects requests without an authenticated session.
     */
    @Test
    void me_withoutSession_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Not authenticated"));
    }

    /**
     * Verifies that logout invalidates the current server-side session.
     *
     * Important:
     * - No Authorization header is used
     * - No Bearer token is used
     * - Logout works using the current backend session
     */
    @Test
    void logout_withValidSession_returns204AndInvalidatesSession() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("AUTH_USER", "test@demo.com");
        session.setAttribute("AUTH_ROLE", "USER");

        mockMvc.perform(post("/api/v1/auth/logout")
                        .session(session))
                .andExpect(status().isNoContent());

        assertTrue(session.isInvalid());
    }

    /**
     * Verifies that logout is safe even when there is no active session.
     *
     * Logging out while already logged out should not crash the application.
     */
    @Test
    void logout_withoutSession_returns204() throws Exception {
        mockMvc.perform(post("/api/v1/auth/logout"))
                .andExpect(status().isNoContent());
    }
}