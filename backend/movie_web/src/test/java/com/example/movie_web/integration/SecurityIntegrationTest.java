package com.example.movie_web.integration;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.movie_web.model.CheckoutRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

    /*
     * PHASE 6: Integration tests for security configuration of the application.
     * 
     * the goal is to verify:
     * protected endpoint → accessible with valid authentication
     * public endpoint → accessible without authentication
     * 
     * Purpose:
     * - Verify that protected API endpoints require authentication and return 401 Unauthorized when accessed without a valid session.
     * - Verify that protected API endpoints return 200 OK when accessed with a valid authenticated session
     * - Ensure that the security configuration is correctly applied to all relevant API endpoints.
     */
@SpringBootTest(properties = {
    "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration"
})
@AutoConfigureMockMvc
class SecurityIntegrationTest {

    private static final String TEST_EMAIL = "test@demo.com";

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper =
            new ObjectMapper().registerModule(new JavaTimeModule());
    
    private MockHttpSession createUserSession() {
        MockHttpSession session = new MockHttpSession();

        session.setAttribute("AUTH_USER", TEST_EMAIL);
        session.setAttribute("AUTH_ROLE", "USER");

        return session;
    }

// ---PROTECTED---
    @Test
    void cart_withoutSession_returns403() throws Exception {
        mockMvc.perform(get("/api/v1/cart"))
                .andExpect(status().isForbidden());
    }

    @Test
    void checkout_withoutSession_returns403() throws Exception {
        mockMvc.perform(post("/api/v1/cart/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Test",
                                  "lastName": "User",
                                  "creditCard": "1234567812345678"
                                }
                                """))
                .andExpect(status().isForbidden());
    }

// ---PUBLIC---
    @Test
    void moviesSearch_publicEndpoint_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/movies/search")
                        .param("title", "Shadn")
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
    void byGenre_publicEndpoint_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/movies/by-genre/1")
                        .param("page", "0")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.pageNumber").value(0))
                .andExpect(jsonPath("$.pageSize").value(10));
    }

// ---PROTECTED WITH VALID SESSION---
    @Test
    void cart_withValidSession_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/cart")
                        .session(createUserSession()))
                .andExpect(status().isOk());
    }

@Test
    void checkout_withValidSession_returns200() throws Exception {
        MockHttpSession session = createUserSession();
        CheckoutRequest req = new CheckoutRequest();
        req.setFirstName("Shadn");
        req.setLastName("Alsaif");
        req.setCardNumber("9999000011112222");
        req.setExpirationDate(LocalDate.of(2030, 12, 31)); 

        mockMvc.perform(post("/api/v1/cart/checkout")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Checkout successful"));
    }
}