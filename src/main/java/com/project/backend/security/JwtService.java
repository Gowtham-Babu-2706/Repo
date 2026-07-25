package com.project.backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * JwtService — creates and validates JSON Web Tokens for the application.
 *
 * Algorithm  : HMAC-SHA256 (HS256)
 * Secret     : Hard-coded string (≥256 bits). Move to application.properties or
 *              a secrets manager before going to production.
 * Subject    : The user's username (used consistently across all token operations).
 * Expiry     : 24 hours from issuance.
 *
 * Used by:
 *   - AuthController         — generate tokens after login/register
 *   - OAuthSuccessHandler    — generate tokens after GitHub OAuth
 *   - JwtAuthenticationFilter— validate tokens on every protected request
 */
@Service
public class JwtService {

    // NOTE: In production, externalize this to application.properties or a vault
    private static final String SECRET_STRING = "your-super-secret-key-that-is-at-least-256-bits-long-otherwise-it-will-throw-an-exception-1234567890";
    private final SecretKey key = Keys.hmacShaKeyFor(SECRET_STRING.getBytes(StandardCharsets.UTF_8));

    /** Token lifetime: 24 hours in milliseconds. */
    private static final long JWT_TOKEN_VALIDITY = 24 * 60 * 60 * 1000;

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    public String generateToken(String username) {
        Map<String, Object> claims = new HashMap<>();
        return createToken(claims, username);
    }

    private String createToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + JWT_TOKEN_VALIDITY))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    public Boolean validateToken(String token, String username) {
        final String extractedUsername = extractUsername(token);
        return (extractedUsername.equals(username) && !isTokenExpired(token));
    }
}
