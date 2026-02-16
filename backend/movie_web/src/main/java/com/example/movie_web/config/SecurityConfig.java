package com.example.movie_web.config;

import com.example.movie_web.security.JwtAuthFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.http.HttpMethod;
import java.util.List;

/**
 * Spring Security configuration.
 *
 * This app uses stateless JWT authentication:
 * - No server session (STATELESS)
 * - Token is sent in Authorization header
 *
 * Routes:
 * - /api/auth/login  -> public
 * - /api/auth/logout -> public (logout is client-side for JWT)
 * - All other routes -> protected (require valid JWT)
 *
 * CORS:
 * - Allows Angular dev server at http://localhost:4200
 *
 * TODO:
 * - If you add more public endpoints, permit them explicitly.
 */
@Configuration
public class SecurityConfig {

    private final JwtAuthFilter jwtFilter;

    /**
     * Allowed origin for CORS.
     * Reads from application.yml:
     *   app.cors.allowed-origin: "http://localhost:4200"
     *
     * Default fallback is localhost:4200 if the property is missing.
     */
    @Value("${app.cors.allowed-origin}")
    private String allowedOrigin;

    public SecurityConfig(JwtAuthFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    /**
     * Main security filter chain.
     * Order matters:
     * - JwtAuthFilter must run before UsernamePasswordAuthenticationFilter.
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                // Disable CSRF because we are not using cookies/sessions for auth
                .csrf(csrf -> csrf.disable())

                // Enable CORS with our configuration source below
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // Stateless JWT: no HttpSession stored on server
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Define which routes are public vs protected
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/login").permitAll()
                        .requestMatchers("/api/auth/logout").permitAll()

                        // Added for development:
                        // Allow access to actuator and Swagger endpoints without authentication
                        .requestMatchers("/actuator/**").permitAll()
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()

                        // ADDED: allow Phase 2 mock endpoints (no auth)
                        .requestMatchers(HttpMethod.GET, "/api/movies/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/stars/**").permitAll()

                        .anyRequest().authenticated()
                )

                // Inject JWT filter into Spring Security pipeline
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)

                .build();
    }

    /**
     * CORS configuration for frontend development.
     *
     * Allows:
     * - Origin: from application.yml (default http://localhost:4200)
     * - Headers: Authorization (and others)
     * - Methods: GET/POST/PUT/DELETE/OPTIONS
     *
     * Note:
     * - With JWT in headers, allowCredentials can stay false.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // Angular dev server origin
        config.setAllowedOrigins(List.of(allowedOrigin));

        // Common HTTP methods for APIs
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));

        // Allow Authorization header (Bearer token) + any other headers
        // TODO: Restrict headers if we want stricter security.
        config.setAllowedHeaders(List.of("*"));

        // JWT header-only -> no cookies required
        config.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
