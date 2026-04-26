package com.example.movie_web.integration;

import com.example.movie_web.model.CartItem;
import com.example.movie_web.model.CheckoutRequest;
import com.example.movie_web.model.CreditCard;
import com.example.movie_web.model.Customer;
import com.example.movie_web.model.Movie;
import com.example.movie_web.repository.CustomerRepository;
import com.example.movie_web.repository.MovieRepository;
import com.example.movie_web.repository.SaleRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import jakarta.persistence.EntityManager;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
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

    @DynamicPropertySource
    static void configureIsolatedDataSource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () ->
                "jdbc:h2:mem:cartapi;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE");
        registry.add("spring.datasource.username", () -> "sa");
        registry.add("spring.datasource.password", () -> "");
        registry.add("spring.datasource.driver-class-name", () -> "org.h2.Driver");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.jpa.properties.hibernate.dialect", () -> "org.hibernate.dialect.H2Dialect");
        // Movie.year is a reserved identifier in H2; quoting avoids DDL failure so the schema (including movies) exists.
        registry.add("spring.jpa.properties.hibernate.globally_quoted_identifiers", () -> "true");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Autowired
    private SaleRepository saleRepository;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    private void seedCheckoutIntegrationData() {
        TransactionTemplate tx = new TransactionTemplate(transactionManager);
        tx.executeWithoutResult(status -> {
            saleRepository.deleteAllInBatch();

            if (entityManager.find(CreditCard.class, "cc-cart-api") == null) {
                CreditCard cc = new CreditCard();
                cc.setId("cc-cart-api");
                cc.setFirstName("Cart");
                cc.setLastName("Api");
                cc.setExpiration(LocalDate.of(2030, 12, 31));
                entityManager.persist(cc);
                entityManager.flush();
            }

            if (!customerRepository.existsById(1)) {
                Customer c = new Customer();
                c.setFirstName("Cart");
                c.setLastName("Api");
                c.setCcId("cc-cart-api");
                c.setAddress("Test address");
                c.setEmail("cart-api@test");
                c.setPassword("pw");
                customerRepository.save(c);
            }

            if (!movieRepository.existsById("tt0111161")) {
                Movie m = new Movie();
                m.setId("tt0111161");
                m.setTitle("Integration Movie");
                m.setYear(1994);
                m.setDirector("Test Director");
                movieRepository.save(m);
            }
        });
    }

    @Test
    void cart_fullFlow_works() throws Exception {
        seedCheckoutIntegrationData();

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
        req.setCardNumber("4242424242424242");
        req.setExpirationDate(LocalDate.of(2030, 12, 31));

        mockMvc.perform(post("/api/v1/cart/checkout")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Checkout successful"))
                .andExpect(jsonPath("$.data.saleIds").isArray())
                .andExpect(jsonPath("$.data.saleIds.length()").value(3))
                .andExpect(jsonPath("$.data.customerId").value(1));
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
