package com.example.movie_web.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.example.movie_web.TestEnvInitializer;
import org.springframework.test.context.ContextConfiguration;
/**
 * Integration tests for backend security configuration.
 *
 * Security rule for this project:
 * - Login and registration are public.
 * - Movie browsing/search/details APIs are public.
 * - Cart and checkout APIs are protected.
 *
 * Important:
 * This test uses real Spring Security filters because addFilters=false is NOT used.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ContextConfiguration(initializers = TestEnvInitializer.class)
class SecurityIntegrationTest {

    private static final String AUTH_USER = "AUTH_USER";
    private static final String AUTH_ROLE = "AUTH_ROLE";

    private static final String TEST_EMAIL = "test@demo.com";

    @Autowired
    private MockMvc mockMvc;

    /**
     * Creates a fake authenticated backend session for testing protected endpoints.
     *
     * These keys must match the keys used by the backend session authentication logic.
     */
    private MockHttpSession createUserSession() {
        MockHttpSession session = new MockHttpSession();

        session.setAttribute(AUTH_USER, TEST_EMAIL);
        session.setAttribute(AUTH_ROLE, "USER");

        return session;
    }

    /**
     * Some Spring Security setups return 401 for unauthenticated requests,
     * others return 403. Both mean the protected endpoint is blocked.
     */
    private ResultMatcher isBlocked() {
        return status().is(anyOf(is(401), is(403)));
    }

    // -------------------------------------------------------------------------
    // PUBLIC AUTH ENDPOINTS
    // -------------------------------------------------------------------------

    @Test
    void login_publicEndpoint_isReachableWithoutSession() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "wrong@example.com",
                                  "password": "wrong-password"
                                }
                                """))
                /*
                 * Wrong credentials should return 401 from the controller/service.
                 * This proves Spring Security did not block access before reaching login.
                 */
                .andExpect(status().isUnauthorized());
    }

    @Test
    void register_publicEndpoint_isReachableWithoutSession() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Security",
                                  "lastName": "Test",
                                  "email": "security-test@example.com",
                                  "password": "Password123!",
                                  "address": "Test Address",
                                  "ccId": "1234567890123"
                                }
                                """))
                /*
                 * Register is public. Depending on validation/database state,
                 * it may return success, bad request, or conflict.
                 * The important point: it should not be blocked by security.
                 */
                .andExpect(status().is(anyOf(is(200), is(201), is(400), is(409))));
    }

    // -------------------------------------------------------------------------
    // PUBLIC MOVIE ENDPOINTS
    // -------------------------------------------------------------------------

    @Test
    void moviesSearch_publicEndpoint_returns200WithoutSession() throws Exception {
        mockMvc.perform(get("/api/v1/movies/search")
                        .param("title", "road")
                        .param("page", "0")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.pageNumber").value(0))
                .andExpect(jsonPath("$.pageSize").value(10))
                .andExpect(jsonPath("$.totalElements").exists())
                .andExpect(jsonPath("$.totalPages").exists());
    }

    @Test
    void genres_publicEndpoint_returns200WithoutSession() throws Exception {
        mockMvc.perform(get("/api/v1/movies/genres"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void browseByGenre_publicEndpoint_returns200WithoutSession() throws Exception {
        mockMvc.perform(get("/api/v1/movies/by-genre/1")
                        .param("page", "0")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.pageNumber").value(0))
                .andExpect(jsonPath("$.pageSize").value(10));
    }

    @Test
    void browseByTitleChar_publicEndpoint_returns200WithoutSession() throws Exception {
        mockMvc.perform(get("/api/v1/movies/by-title-char/A")
                        .param("page", "0")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.pageNumber").value(0))
                .andExpect(jsonPath("$.pageSize").value(10));
    }

    @Test
    void movieDetails_publicEndpoint_returns200WithoutSession() throws Exception {
        mockMvc.perform(get("/api/v1/movies/movies/tt0443649"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("tt0443649"))
                .andExpect(jsonPath("$.title").exists());
    }

    @Test
    void starDetails_publicEndpoint_returns200WithoutSession() throws Exception {
        mockMvc.perform(get("/api/v1/movies/stars/nm0000151"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("nm0000151"))
                .andExpect(jsonPath("$.name").exists());
    }

    // -------------------------------------------------------------------------
    // PROTECTED CART/CHECKOUT WITHOUT SESSION
    // -------------------------------------------------------------------------

    @Test
    void cart_withoutSession_isBlocked() throws Exception {
        mockMvc.perform(get("/api/v1/cart"))
                .andExpect(isBlocked());
    }

    @Test
    void addToCart_withoutSession_isBlocked() throws Exception {
        mockMvc.perform(post("/api/v1/cart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "movieId": "tt0443649",
                                  "quantity": 1
                                }
                                """))
                .andExpect(isBlocked());
    }

    @Test
    void checkout_withoutSession_isBlocked() throws Exception {
        mockMvc.perform(post("/api/v1/cart/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Test",
                                  "lastName": "User",
                                  "cardNumber": "1234567890123",
                                  "expirationDate": "2030-12-31"
                                }
                                """))
                .andExpect(isBlocked());
    }

    // -------------------------------------------------------------------------
    // PROTECTED CART/CHECKOUT WITH VALID SESSION
    // -------------------------------------------------------------------------

    @Test
    void cart_withValidSession_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/cart")
                        .session(createUserSession()))
                .andExpect(status().isOk());
    }

    @Test
    void addToCart_withValidSession_returns200() throws Exception {
        mockMvc.perform(post("/api/v1/cart")
                        .session(createUserSession())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "movieId": "tt0443649",
                                  "quantity": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}