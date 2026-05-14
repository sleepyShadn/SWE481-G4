package com.example.movie_web.integration;

import com.example.movie_web.model.CreditCard;
import com.example.movie_web.model.Customer;
import com.example.movie_web.model.auth.LoginRequest;
import com.example.movie_web.repository.CreditCardRepository;
import com.example.movie_web.repository.CustomerRepository;
import com.example.movie_web.repository.SaleRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import com.example.movie_web.TestEnvInitializer;
import org.springframework.test.context.ContextConfiguration;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
@ContextConfiguration(initializers = TestEnvInitializer.class)
class AuthApiIntegrationTest {

    private static final String TEST_EMAIL = "mylove.shahad@gmail.com";
    private static final String TEST_PASSWORD = "123456";
    private static final String TEST_CARD_ID = "1234567890123";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private CreditCardRepository creditCardRepository;

    @Autowired
    private SaleRepository saleRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void seedAuthUser() {
        /*
         * GitHub Actions does not guarantee that test@demo.com exists.
         * So the auth integration test must create its own user.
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

        creditCardRepository.deleteById(TEST_CARD_ID);

        CreditCard card = new CreditCard();
        card.setId(TEST_CARD_ID);
        card.setFirstName("Test");
        card.setLastName("User");
        card.setExpiration(LocalDate.of(2030, 12, 31));
        creditCardRepository.save(card);

        Customer customer = new Customer();
        customer.setFirstName("Test");
        customer.setLastName("User");
        customer.setCcId(TEST_CARD_ID);
        customer.setAddress("Riyadh");
        customer.setEmail(TEST_EMAIL);
        customer.setPassword(TEST_PASSWORD);
        customerRepository.save(customer);
    }

    @Test
    void login_validCredentials_returns200AndCreatesServerSideSession() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail(TEST_EMAIL);
        req.setPassword(TEST_PASSWORD);

        var result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(TEST_EMAIL))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.token").doesNotExist())
                .andReturn();

        HttpSession session = result.getRequest().getSession(false);

        assertNotNull(session);
        assertEquals(TEST_EMAIL, session.getAttribute("AUTH_USER"));
        assertEquals("USER", session.getAttribute("AUTH_ROLE"));
    }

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

    @Test
    void me_withValidSession_returnsAuthenticatedUser() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("AUTH_USER", TEST_EMAIL);
        session.setAttribute("AUTH_ROLE", "USER");

        mockMvc.perform(get("/api/v1/auth/me")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(TEST_EMAIL))
                .andExpect(jsonPath("$.role").value("USER"));
    }

    @Test
    void me_withoutSession_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Not authenticated"));
    }

    @Test
    void logout_withValidSession_returns204AndInvalidatesSession() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("AUTH_USER", TEST_EMAIL);
        session.setAttribute("AUTH_ROLE", "USER");

        mockMvc.perform(post("/api/v1/auth/logout")
                        .session(session))
                .andExpect(status().isNoContent());

        assertTrue(session.isInvalid());
    }

    @Test
    void logout_withoutSession_returns204() throws Exception {
        mockMvc.perform(post("/api/v1/auth/logout"))
                .andExpect(status().isNoContent());
    }
}