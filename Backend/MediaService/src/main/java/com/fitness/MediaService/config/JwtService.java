package com.fitness.MediaService.config;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Service
public class JwtService {

    @Value("${jwt.secretKey}")
    private String secretKey;

    // =========================
    // Generate Signing Key
    // =========================

    private SecretKey getSigningKey() {

        byte[] keyBytes =
                secretKey.getBytes(StandardCharsets.UTF_8);

        if (keyBytes.length < 32) {
            throw new IllegalStateException(
                    "JWT secret must be at least 32 bytes for HS256"
            );
        }

        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String extractUserId(String token) {

        Claims claims = extractAllClaims(token);

        String userId = claims.getSubject();

        if (userId == null || userId.isBlank()) {
            throw new JwtException(
                    "User ID not found in JWT token"
            );
        }

        return userId;
    }

    // =========================
    // Validate JWT
    // =========================

    public boolean isTokenValid(String token) {

        try {

            Claims claims = extractAllClaims(token);

            return claims.getSubject() != null
                    && !claims.getSubject().isBlank();

        } catch (JwtException | IllegalArgumentException exception) {

            return false;
        }
    }

    // =========================
    // Extract Claims
    // =========================

    private Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
