package com.example.movie_web.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Session authentication filter for Phase 6.
 *
 * Main responsibility:
 * - Read authenticated user information from the server-side HttpSession
 * - Convert the session user into a Spring Security Authentication object
 * - Allow Spring Security rules like .authenticated() to work with server-side sessions
 *
 * Why this is needed:
 * - The project no longer uses JWT/localStorage authentication
 * - The backend stores AUTH_USER and AUTH_ROLE inside HttpSession after login
 * - Spring Security does not automatically treat custom session attributes as authentication
 * - This filter bridges the session data into Spring Security's authentication context
 */
@Component
public class SessionAuthFilter extends OncePerRequestFilter {

    /**
     * Session key used to store the authenticated user's email.
     */
    private static final String AUTH_USER = "AUTH_USER";

    /**
     * Session key used to store the authenticated user's role.
     */
    private static final String AUTH_ROLE = "AUTH_ROLE";

    /**
     * Runs once per request and checks whether the current request has
     * a valid authenticated server-side session.
     *
     * If AUTH_USER exists in the session, the filter creates a Spring Security
     * Authentication object so protected endpoints can be accessed.
     *
     * @param request current HTTP request
     * @param response current HTTP response
     * @param filterChain remaining filters in the chain
     * @throws ServletException if filtering fails
     * @throws IOException if request/response handling fails
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        /*
         * Do not create a new session here.
         * Only read the existing session if the browser already has one.
         */
        HttpSession session = request.getSession(false);

        /*
         * Only set authentication if:
         * - a session exists
         * - AUTH_USER exists in the session
         * - SecurityContext is not already authenticated
         */
        if (session != null
                && session.getAttribute(AUTH_USER) != null
                && SecurityContextHolder.getContext().getAuthentication() == null) {

            String email = session.getAttribute(AUTH_USER).toString();

            Object roleValue = session.getAttribute(AUTH_ROLE);
            String role = roleValue == null ? "USER" : roleValue.toString();

            /*
             * Spring Security usually expects roles as authorities.
             * We store USER in the session and expose it as USER authority.
             */
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            email,
                            null,
                            List.of(new SimpleGrantedAuthority(role))
                    );

            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }
}