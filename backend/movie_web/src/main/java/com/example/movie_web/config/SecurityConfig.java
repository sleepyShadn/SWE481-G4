package com.example.movie_web.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.example.movie_web.security.SessionAuthFilter;

/**
 * Spring Security configuration for the Movie Web application.
 *
 * Main responsibilities:
 * - Configure which backend endpoints are public and which endpoints require authentication
 * - Enable CORS so the Angular frontend can communicate with the Spring Boot backend
 * - Enable credentials so the browser can send the server-side session cookie
 * - Use server-side sessions instead of storing authentication tokens in localStorage
 *
 * Phase 6 requirement:
 * - Authentication must be managed by the backend using server-side sessions
 * - Protected resources must not be accessible unless the backend verifies the user session
 */
@Configuration
public class SecurityConfig {

    /**
     * Filter that converts server-side session data into Spring Security authentication.
     */
    private final SessionAuthFilter sessionAuthFilter;

    /**
     * Allowed frontend origin.
     *
     * Default value is the Angular HTTPS development server.
     * This value can be overridden in application.yml using FRONTEND_URL.
     */
    @Value("${app.cors.allowed-origin:https://localhost:4200}")
    private String allowedOrigin;

    /**
     * Constructor injection for the session authentication filter.
     *
     * @param sessionAuthFilter filter used to authenticate requests based on HttpSession
     */
    public SecurityConfig(SessionAuthFilter sessionAuthFilter) {
        this.sessionAuthFilter = sessionAuthFilter;
    }

    /**
     * Defines the security rules for the backend API.
     *
     * Important:
     * - JWT filter is intentionally not used here because Phase 6 requires server-side sessions
     * - SessionCreationPolicy.IF_REQUIRED allows Spring/backend to create and use HTTP sessions
     * - Public endpoints include login, register, and movie browsing
     * - Cart endpoints are protected and require an authenticated session
     *
     * @param http Spring Security HTTP configuration object
     * @return configured security filter chain
     * @throws Exception if Spring Security configuration fails
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                // CSRF is disabled for this course API because the frontend communicates
                // with the backend using REST requests during development.
                .csrf(csrf -> csrf.disable())

                // Enable CORS using the configuration defined below.
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // Use server-side sessions when required.
                // This replaces the previous stateless JWT/localStorage approach.
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))

                // Define authorization rules for every backend endpoint.
                .authorizeHttpRequests(auth -> auth
                        // Allow browser preflight requests.
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Public authentication endpoints.
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/register").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/login").permitAll()

                        // Protect movie browsing endpoints via server-side session authentication.
                        .requestMatchers(HttpMethod.GET, "/api/v1/movies/**").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/v1/stars/**").authenticated()

                        // These endpoints manually check the server-side session.
                        .requestMatchers(HttpMethod.GET, "/api/v1/auth/me").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/logout").permitAll()

                        // Protected cart endpoints.
                        // A user must have a valid authenticated backend session.
                        .requestMatchers("/api/v1/cart/**").authenticated()

                        // Any other endpoint requires authentication by default.
                        .anyRequest().authenticated()
                )

                /*
                 * Add the custom session authentication filter before Spring Security's
                 * username/password filter so session-based authentication is available
                 * before authorization rules are evaluated.
                 */
                .addFilterBefore(sessionAuthFilter, UsernamePasswordAuthenticationFilter.class)

                // No JWT filter is added here because authentication is session-based.
                .build();
    }

    /**
     * Configures CORS for frontend-backend communication.
     *
     * Important:
     * - allowCredentials(true) is required for session cookies
     * - allowedOrigin must not be "*" when credentials are enabled
     *
     * @return CORS configuration source used by Spring Security
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(List.of(allowedOrigin));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));

        // Required so the browser sends the JSESSIONID cookie with requests.
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return source;
    }
}