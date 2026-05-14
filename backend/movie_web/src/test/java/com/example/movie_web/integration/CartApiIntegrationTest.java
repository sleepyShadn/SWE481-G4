package com.example.movie_web.integration;

import com.example.movie_web.TestEnvInitializer;
import com.example.movie_web.model.CartItem;
import com.example.movie_web.model.CheckoutRequest;
import com.example.movie_web.model.CreditCard;
import com.example.movie_web.model.Customer;
import com.example.movie_web.model.Movie;
import com.example.movie_web.repository.CreditCardRepository;
import com.example.movie_web.repository.CustomerRepository;
import com.example.movie_web.repository.MovieRepository;
import com.example.movie_web.repository.SaleRepository;
import com.example.movie_web.service.EncryptionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ContextConfiguration(initializers = TestEnvInitializer.class)
class CartApiIntegrationTest {

    private static final String AUTH_USER = "AUTH_USER";
    private static final String AUTH_ROLE = "AUTH_ROLE";


    private static final String TEST_EMAIL = "cart.integration@test.com";
    private static final String TEST_PASSWORD = "123456";


    private static final String TEST_RAW_CARD_NUMBER = "12345678910111213141";

    private static final String TEST_FIRST_NAME = "sho";
    private static final String TEST_LAST_NAME = "roro";
    private static final LocalDate TEST_EXPIRATION = LocalDate.of(2030, 12, 15);
    private static final String TEST_ADDRESS = "arawdah-shariehAlhijazi-riyadh";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private CreditCardRepository creditCardRepository;

    @Autowired
    private SaleRepository saleRepository;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private EncryptionService encryptionService;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private Integer savedCustomerId;
    private String existingMovieId;

    @BeforeEach
    void seedCheckoutData() {
        /*
         * Use one real movie from the local database.
         * This avoids hardcoding a movie ID that may not exist on another machine.
         */
        Movie movie = movieRepository.findAll(PageRequest.of(0, 1))
                .stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No movies found in test database"));

        existingMovieId = movie.getId();
        assertThat(existingMovieId).isNotBlank();

        /*
         * Clean old test customer and related sales.
         */
        customerRepository.findByEmailIgnoreCase(TEST_EMAIL).ifPresent(existingCustomer -> {
            saleRepository.deleteAll(
                    saleRepository.findAll()
                            .stream()
                            .filter(sale -> sale.getCustomerId().equals(existingCustomer.getId()))
                            .toList()
            );

            String oldEncryptedCardId = existingCustomer.getCcId();

            customerRepository.delete(existingCustomer);

            if (oldEncryptedCardId != null && !oldEncryptedCardId.isBlank()) {
                creditCardRepository.deleteById(oldEncryptedCardId);
            }
        });

        /*
         * Clean broken old plain-text card from previous failed test versions.
         */
        creditCardRepository.deleteById(TEST_RAW_CARD_NUMBER);

        /*
         * Real backend behavior:
         * - User enters raw card number.
         * - Backend stores encrypted card number in creditcards.id.
         * - Customer.ccId also points to the encrypted card ID.
         */
        String encryptedCardNumber = encryptionService.encrypt(TEST_RAW_CARD_NUMBER);

        CreditCard card = new CreditCard();
        card.setId(encryptedCardNumber);
        card.setFirstName(TEST_FIRST_NAME);
        card.setLastName(TEST_LAST_NAME);
        card.setExpiration(TEST_EXPIRATION);
        creditCardRepository.save(card);

        Customer customer = new Customer();
        customer.setFirstName(TEST_FIRST_NAME);
        customer.setLastName(TEST_LAST_NAME);
        customer.setCcId(encryptedCardNumber);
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
        item.setMovieId(existingMovieId);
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
                .andExpect(jsonPath("$.data.cart[0].movieId").value(existingMovieId));

        mockMvc.perform(put("/api/v1/cart/" + existingMovieId)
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

        /*
         * Checkout receives the RAW card number from the user.
         * The service decrypts the stored DB card and compares it with this value.
         */
        req.setCardNumber(TEST_RAW_CARD_NUMBER);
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