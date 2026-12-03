package com.electionpoll.auth.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IdentityHasherTest {

    @Test
    void sameInputAndPepperProduceSameHash() {
        IdentityHasher hasher = new IdentityHasher("test-pepper-value");
        String h1 = hasher.hash("PAN", "ABCDE1234F");
        String h2 = hasher.hash("PAN", "ABCDE1234F");
        assertEquals(h1, h2);
    }

    @Test
    void differentPepperProducesDifferentHash() {
        IdentityHasher hasherA = new IdentityHasher("pepper-a");
        IdentityHasher hasherB = new IdentityHasher("pepper-b");
        assertNotEquals(hasherA.hash("PAN", "ABCDE1234F"), hasherB.hash("PAN", "ABCDE1234F"));
    }

    @Test
    void differentDocumentTypesHashDifferentlyEvenWithSameNumber() {
        // Domain separation: the same digits as a VOTER_ID vs AADHAAR must not collide.
        IdentityHasher hasher = new IdentityHasher("test-pepper-value");
        assertNotEquals(
            hasher.hash("VOTER_ID", "123456789012"),
            hasher.hash("AADHAAR", "123456789012"));
    }

    @Test
    void rejectsMissingPepper() {
        assertThrows(IllegalStateException.class, () -> new IdentityHasher(""));
        assertThrows(IllegalStateException.class, () -> new IdentityHasher(null));
    }

    @Test
    void outputIsHexSha256Length() {
        IdentityHasher hasher = new IdentityHasher("test-pepper-value");
        String hash = hasher.hash("PAN", "ABCDE1234F");
        assertEquals(64, hash.length()); // SHA-256 -> 32 bytes -> 64 hex chars
    }
}
