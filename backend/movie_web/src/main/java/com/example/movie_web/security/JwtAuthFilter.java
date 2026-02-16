package com.example.movie_web.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * JWT authentication filter.
 *
 * Runs once per request. If the request contains:
 *   Authorization: Bearer <token>
 * then it will:
 *  1) validate + parse the token
 *  2) extract user identity (email) + role
 *  3) create Spring Security Authentication
 *  4) store it in SecurityContext
 *
 * Controllers can then access the user via:
 *   - Authentication parameter
 *   - SecurityContextHolder.getContext().getAuthentication()
 *
 * Notes:
 * - If token is missing, request continues as anonymous.
 * - If token is invalid/expired, we clear context and continue.
 *
 * TODO :
 * - return 401 when token is invalid instead of continuing.
 * -
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwt;

    public JwtAuthFilter(JwtService jwt) {
        this.jwt = jwt;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {


        // Read Authorization header
        String header = req.getHeader("Authorization");

        // If no token provided -> continue without authentication
        if (header == null || !header.startsWith("Bearer ")) {
            chain.doFilter(req, res);
            return;
        }

        // Strip "Bearer " prefix
        String token = header.substring(7);

        try {
            // Validate and parse token (signature + expiry)
            Claims claims = jwt.parse(token).getBody();

            // Subject is the email (we set it during token creation)
            String email = claims.getSubject();

            // "role" is a custom claim we add in JwtService.generateToken()
            String role = claims.get("role", String.class);

            // Build Spring Security Authentication object
            var auth = new UsernamePasswordAuthenticationToken(
                    email,
                    null,
                    List.of(new SimpleGrantedAuthority(role))
            );

            // Put Authentication into SecurityContext
            SecurityContextHolder.getContext().setAuthentication(auth);

        } catch (Exception ignored) {
            // Token invalid or expired:
            // - Do NOT set authentication
            // - Clear any existing context to avoid leaking previous auth
            SecurityContextHolder.clearContext();

            // Return 401 Unauthorized if token is invalid/expired
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        // Continue filter chain
        chain.doFilter(req, res);
    }
}
