package com.example.movie_web.integration;

import com.example.movie_web.model.CartItem;
import com.example.movie_web.model.CheckoutRequest;
import com.example.movie_web.model.CreditCard;
import com.example.movie_web.model.Customer;
import com.example.movie_web.repository.CreditCardRepository;
import com.example.movie_web.repository.CustomerRepository;
import com.example.movie_web.repository.SaleRepository;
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

    private static final String AUTH_USER = "AUTH_USER";
    private static final String AUTH_ROLE = "AUTH_ROLE";

    private static final String TEST_EMAIL = "jbrown.integration@test.com";
    private static final String TEST_PASSWORD = "keyboard";

    /*
     * Use a unique test-only card number.
     * Do not reuse seeded project IDs like 490001 because they may already be
     * referenced by old sales/customers in the real development database.
     */
    private static final String TEST_CARD_ID = "9999000011112222";

    private static final String TEST_FIRST_NAME = "James";
    private static final String TEST_LAST_NAME = "Brown";
    private static final LocalDate TEST_EXPIRATION = LocalDate.of(2030, 12, 31);

    private static final String TEST_ADDRESS = "530 White Ave., Los Angeles, CA 91701";

    private static final String EXISTING_MOVIE_ID = "tt0421974";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private CreditCardRepository creditCardRepository;

    @Autowired
    private SaleRepository saleRepository;

    private final ObjectMapper objectMapper =
            new ObjectMapper().registerModule(new JavaTimeModule());

    private Integer savedCustomerId;

    @BeforeEach
    void seedCheckoutData() {
        /*
         * Clean old test customer by email, not by hardcoded ID.
         * This avoids optimistic locking problems and avoids touching real seeded users.
         */
        customerRepository.findByEmailIgnoreCase(TEST_EMAIL).ifPresent(existingCustomer -> {
            saleRepository.deleteAll(
                    saleRepository.findAll()
                            .stream()
                            .filter(sale -> sale.getCustomerId().equals(existingCustomer.getId()))
                            .toList()
            );

            customerRepository.delete(existingCustomer);
        });

        /*
         * After the customer is deleted, the test card can be safely deleted.
         */
        creditCardRepository.deleteById(TEST_CARD_ID);

        CreditCard card = new CreditCard();
        card.setId(TEST_CARD_ID);
        card.setFirstName(TEST_FIRST_NAME);
        card.setLastName(TEST_LAST_NAME);
        card.setExpiration(TEST_EXPIRATION);
        creditCardRepository.save(card);

        Customer customer = new Customer();

        /*
         * Do NOT set customer ID manually.
         * Let the database generate the ID to avoid ObjectOptimisticLockingFailure.
         */
        customer.setFirstName(TEST_FIRST_NAME);
        customer.setLastName(TEST_LAST_NAME);
        customer.setCcId(TEST_CARD_ID);
        customer.setAddress(TEST_ADDRESS);
        customer.setEmail(TEST_EMAIL);
        customer.setPassword(TEST_PASSWORD);

        Customer savedCustomer = customerRepository.save(customer);
        savedCustomerId = savedCustomer.getId();
    }

    private MockHttpSession authenticatedSession() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(AUTH_USER, TEST_EMAIL);
        session.setAttribute(AUTH_ROLE, "USER");
        return session;
    }

    @Test
    void cart_fullFlow_works() throws Exception {
        MockHttpSession session = authenticatedSession();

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
        req.setFirstName(TEST_FIRST_NAME);
        req.setLastName(TEST_LAST_NAME);
        req.setCardNumber(TEST_CARD_ID);
        req.setExpirationDate(TEST_EXPIRATION);

        mockMvc.perform(post("/api/v1/cart/checkout")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Checkout successful"))
                .andExpect(jsonPath("$.data.customerId").value(savedCustomerId))
                .andExpect(jsonPath("$.data.saleIds").isArray());
    }

    @Test
    void add_invalidPayload_returns400() throws Exception {
        MockHttpSession session = authenticatedSession();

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
        MockHttpSession session = authenticatedSession();

        mockMvc.perform(delete("/api/v1/cart")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Cart cleared"));
    }
}