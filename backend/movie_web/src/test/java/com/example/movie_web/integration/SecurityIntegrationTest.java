package com.example.movie_web.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

    /*
     * PHASE 6: Integration tests for security configuration of the application.
     * 
     * the goal is to verify:
     * protected endpoint → accessible with valid authentication
     * 
     * Purpose:
     * - Verify that protected API endpoints require authentication and return 401 Unauthorized when accessed without a valid session.
     * - Verify that protected API endpoints return 200 OK when accessed with a valid authenticated session
     * - Ensure that the security configuration is correctly applied to all relevant API endpoints.
     */

@SpringBootTest
@AutoConfigureMockMvc
class SecurityIntegrationTest {

    private static final String TEST_EMAIL = "test@demo.com";

    @Autowired
    private MockMvc mockMvc;

    private MockHttpSession createUserSession() {

        MockHttpSession session = new MockHttpSession();

        session.setAttribute("AUTH_USER", TEST_EMAIL);
        session.setAttribute("AUTH_ROLE", "USER");

        return session;
    }

    //---ACCESS DENIED---
   @Test
    void moviesSearch_withoutSession_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/movies/search"))
                .andExpect(status().isUnauthorized()); 
    }

    @Test
    void genres_withoutSession_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/movies/genres"))
                .andExpect(status().isUnauthorized()); 
    }

    @Test
    void byGenre_withoutSession_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/movies/by-genre/Drama"))
                .andExpect(status().isUnauthorized()); 
    }

    @Test
    void cart_withoutSession_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/cart"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void checkout_withoutSession_returns401() throws Exception {
        mockMvc.perform(post("/api/v1/checkout"))
                .andExpect(status().isUnauthorized());
    }

    //---ACCESS GRANTED---
    @Test
    void moviesSearch_withValidSession_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/movies/search")
                        .session(createUserSession()))
                .andExpect(status().isOk());
    }

    @Test
    void genres_withValidSession_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/movies/genres")
                        .session(createUserSession()))
                .andExpect(status().isOk());
    }

    @Test
    void byGenre_withValidSession_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/movies/by-genre/Drama")
                        .session(createUserSession()))
                .andExpect(status().isOk());
    }

    @Test
    void cart_withValidSession_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/cart")
                        .session(createUserSession()))
                .andExpect(status().isOk());
    }

    @Test
    void checkout_withValidSession_returns200() throws Exception {
        mockMvc.perform(post("/api/v1/checkout")
                        .session(createUserSession()))
                .andExpect(status().isOk());
    }}