package com.electionpoll.auth.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {

    private static final long ACCESS_TOKEN_TTL_MS = 15 * 60 * 1000L;        // 15 minutes
    private static final long REFRESH_TOKEN_TTL_MS = 7 * 24 * 60 * 60 * 1000L; // 7 days

    private final SecretKey signingKey;

    public JwtService(@Value("${security.jwt-secret}") String secret) {
        if (secret == null || secret.length() < 32) {
            throw new IllegalStateException(
                "security.jwt-secret must be >= 32 chars, sourced from AWS Secrets Manager");
        }
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes());
    }

    public String generateAccessToken(String voterId) {
        return buildToken(voterId, ACCESS_TOKEN_TTL_MS, "access");
    }

    public String generateRefreshToken(String voterId) {
        return buildToken(voterId, REFRESH_TOKEN_TTL_MS, "refresh");
    }

    private String buildToken(String subject, long ttlMs, String tokenType) {
        Instant now = Instant.now();
        return Jwts.builder()
            .subject(subject)
            .claim("type", tokenType)
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plusMillis(ttlMs)))
            .signWith(signingKey, SignatureAlgorithm.HS256)
            .compact();
    }

    public String extractVoterId(String token) {
        return Jwts.parser().verifyWith(signingKey).build()
            .parseSignedClaims(token).getPayload().getSubject();
    }

    /**
     * Validates a refresh token (signature + expiry + type=refresh claim) and
     * returns the voter id it was issued for. Throws an unchecked JJWT
     * exception (expired/invalid signature/etc.) which the controller layer
     * maps to a 401.
     */
    public String validateRefreshToken(String token) {
        var claims = Jwts.parser().verifyWith(signingKey).build()
            .parseSignedClaims(token).getPayload();
        if (!"refresh".equals(claims.get("type", String.class))) {
            throw new io.jsonwebtoken.security.SecurityException("Not a refresh token");
        }
        return claims.getSubject();
    }
}
