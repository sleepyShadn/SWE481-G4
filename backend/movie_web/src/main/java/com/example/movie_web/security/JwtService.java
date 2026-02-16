package com.example.movie_web.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.Map;

/**
 * JWT helper/service (HS256).
 *
 * Responsibilities:
 * - Generate tokens (signed JWT)
 * - Parse/validate tokens (signature + expiry)
 *
 * Token structure:
 * - subject: email
 * - claims: { role: "USER" }
 * - iat: issued at
 * - exp: expiration time
 *
 * SECURITY NOTES:
 * - SECRET must be strong and kept out of source control.
 *
 * TODO:
 * - Move SECRET to application.yml or environment variable.
 * - Consider refresh tokens if you need long sessions.
 */
@Service
public class JwtService {

    /**
     * HS256 requires at least 256-bit secret (32+ characters).
     *
     * TODO: do NOT hardcode this in real apps.
     * TODO: Put it in: application.yml or env var.
     */
    private static final String SECRET = "CHANGE_ME_TO_A_32+_CHAR_SECRET_KEY_123456";

    /**
     * Token expiration in seconds.
     * Example: 3600 = 1 hour
     *
     * TODO: If you need better security, reduce expiry and add refresh tokens.
     */
    private static final int EXPIRES_SECONDS = 3600;

    /**
     * Creates the signing key from SECRET.
     */
    private Key key() {
        return Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Expose the expiry for frontend response.
     */
    public int expiresInSeconds() {
        return EXPIRES_SECONDS;
    }

    /**
     * Generates a signed JWT token.
     *
     * @param email subject (identity)
     * @param role  stored as claim "role"
     * @return compact JWT string
     */
    public String generateToken(String email, String role) {
        Date now = new Date();
        Date exp = new Date(now.getTime() + (EXPIRES_SECONDS * 1000L));

        return Jwts.builder()
                .setSubject(email)
                .setIssuedAt(now)
                .setExpiration(exp)
                .addClaims(Map.of("role", role))
                .signWith(key(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Parses and validates the token.
     *
     * Throws exceptions if:
     * - signature invalid
     * - token expired
     * - token malformed
     *
     * @param token JWT string without "Bearer "
     * @return parsed claims
     */
    public Jws<Claims> parse(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key())
                .build()
                .parseClaimsJws(token);
    }
}
