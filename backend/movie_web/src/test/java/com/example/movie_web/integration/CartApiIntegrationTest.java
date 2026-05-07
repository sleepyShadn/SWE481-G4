package com.example.movie_web.integration;

import com.example.movie_web.model.CartItem;
import com.example.movie_web.model.CheckoutRequest;
import com.example.movie_web.model.CreditCard;
import com.example.movie_web.model.Customer;
import com.example.movie_web.repository.CreditCardRepository;
import com.example.movie_web.repository.CustomerRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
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

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private CreditCardRepository creditCardRepository;

    private final ObjectMapper objectMapper =
            new ObjectMapper().registerModule(new JavaTimeModule());

    private static final String EXISTING_MOVIE_ID = "tt0421974";

    @BeforeEach
    void seedCheckoutData() {
        if (!creditCardRepository.existsById("490001")) {
            CreditCard card = new CreditCard();
            card.setId("490001");
            card.setFirstName("James");
            card.setLastName("Brown");
            card.setExpiration(LocalDate.of(2007, 9, 20));
            creditCardRepository.save(card);
        }

        if (!customerRepository.existsById(490001)) {
            Customer customer = new Customer();
            customer.setId(490001);
            customer.setFirstName("James");
            customer.setLastName("Brown");
            customer.setCcId("490001");
            customer.setAddress("530 White Ave., Los Angeles, CA 91701");
            customer.setEmail("jbrown.integration@test.com");
            customer.setPassword("keyboard");
            customerRepository.save(customer);
        }
    }

    @Test
    void cart_fullFlow_works() throws Exception {
        MockHttpSession session = new MockHttpSession();

        CartItem item = new CartItem();
        item.setMovieId(EXISTING_MOVIE_ID);
        item.setQuantity(2);

        mockMvc.perform(post("/api/v1/cart")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(item)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Added to cart"))
                .andExpect(jsonPath("$.data.cart").isArray());

        mockMvc.perform(get("/api/v1/cart")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.cart").isArray())
                .andExpect(jsonPath("$.data.cart[0].movieId").value(EXISTING_MOVIE_ID));

        mockMvc.perform(put("/api/v1/cart/" + EXISTING_MOVIE_ID)
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Quantity updated"))
                .andExpect(jsonPath("$.data.cart[0].quantity").value(3));

        CheckoutRequest req = new CheckoutRequest();
        req.setFirstName("James");
        req.setLastName("Brown");
        req.setCardNumber("490001");
        req.setExpirationDate(LocalDate.of(2007, 9, 20));

        mockMvc.perform(post("/api/v1/cart/checkout")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Checkout successful"))
                .andExpect(jsonPath("$.data.customerId").value(490001))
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

        mockMvc.perform(delete("/api/v1/cart")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Cart cleared"));
    }
}
