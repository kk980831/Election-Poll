package com.electionpoll.auth.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Turns a raw identity document number into a one-way hash that is safe to
 * store and index. The pepper is a server-side secret (AWS Secrets Manager
 * in production) NEVER stored alongside the data — so a stolen DB dump is
 * useless without also compromising the secret store separately.
 *
 * This is deliberately a plain salted hash, not a password-hashing KDF
 * (bcrypt/argon2), because document numbers are looked up by exact match at
 * high volume (millions of voters) rather than authenticated interactively —
 * the pepper plus per-document-type domain separation is what protects it.
 */
@Component
public class IdentityHasher {

    private final String pepper;

    public IdentityHasher(@Value("${security.hash-pepper}") String pepper) {
        if (pepper == null || pepper.isBlank()) {
            throw new IllegalStateException(
                "security.hash-pepper must be set from AWS Secrets Manager / env var, never hardcoded");
        }
        this.pepper = pepper;
    }

    public String hash(String documentTypeName, String normalizedNumber) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String payload = documentTypeName + ":" + normalizedNumber + ":" + pepper;
            byte[] hashed = digest.digest(payload.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashed);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
