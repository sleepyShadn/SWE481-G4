package com.example.movie_web.integration;

import com.example.movie_web.model.CartItem;
import com.example.movie_web.model.CheckoutRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class CartApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @Test
    void cart_fullFlow_works() throws Exception {
        MockHttpSession session = new MockHttpSession();

        CartItem item = new CartItem();
        item.setMovieId("tt0111161");
        item.setQuantity(2);

        mockMvc.perform(post("/api/v1/cart")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(item)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Added to cart"))
                .andExpect(jsonPath("$.data.cart").isArray());

        mockMvc.perform(get("/api/v1/cart").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.cart").isArray())
                .andExpect(jsonPath("$.data.cart[0].movieId").value("tt0111161"));

        mockMvc.perform(put("/api/v1/cart/tt0111161")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Quantity updated"))
                .andExpect(jsonPath("$.data.cart[0].quantity").value(3));

        CheckoutRequest req = new CheckoutRequest();
        req.setFirstName("Shahad");
        req.setLastName("Test");
        req.setCardNumber("1111-2222-3333-4444");
        req.setExpirationDate(LocalDate.of(2030, 12, 31));

        mockMvc.perform(post("/api/v1/cart/checkout")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Checkout successful (mock)"))
                .andExpect(jsonPath("$.data.saleIds").isArray());
    }

    @Test
    void add_invalidPayload_returns400() throws Exception {
        MockHttpSession session = new MockHttpSession();

        CartItem item = new CartItem();
        item.setMovieId("");
        item.setQuantity(0);

        mockMvc.perform(post("/api/v1/cart")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(item)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void clearCart_returns200() throws Exception {
        MockHttpSession session = new MockHttpSession();

        mockMvc.perform(delete("/api/v1/cart").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Cart cleared"));
    }
}
