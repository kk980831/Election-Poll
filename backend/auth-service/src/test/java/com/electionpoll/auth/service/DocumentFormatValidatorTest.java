package com.electionpoll.auth.service;

import com.electionpoll.auth.model.DocumentType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DocumentFormatValidatorTest {

    private final DocumentFormatValidator validator = new DocumentFormatValidator();

    @Test
    void acceptsValidPan() {
        assertTrue(validator.isValidFormat(DocumentType.PAN, "ABCDE1234F"));
    }

    @Test
    void rejectsMalformedPan() {
        assertFalse(validator.isValidFormat(DocumentType.PAN, "1234ABCDEF"));
        assertFalse(validator.isValidFormat(DocumentType.PAN, "ABCDE1234"));
    }

    @Test
    void acceptsValidVoterId() {
        assertTrue(validator.isValidFormat(DocumentType.VOTER_ID, "ABC1234567"));
    }

    @Test
    void rejectsMalformedVoterId() {
        assertFalse(validator.isValidFormat(DocumentType.VOTER_ID, "AB1234567"));
        assertFalse(validator.isValidFormat(DocumentType.VOTER_ID, "123ABCDEFG"));
    }

    @Test
    void acceptsAadhaarWithValidVerhoeffChecksum() {
        // Verified against the same Verhoeff tables used in DocumentFormatValidator.
        assertTrue(validator.isValidFormat(DocumentType.AADHAAR, "234123412346"));
    }

    @Test
    void rejectsAadhaarWithBadChecksum() {
        // Same digits as above but the check digit is wrong — must fail.
        assertFalse(validator.isValidFormat(DocumentType.AADHAAR, "234123412347"));
    }

    @Test
    void rejectsAadhaarWithWrongLength() {
        assertFalse(validator.isValidFormat(DocumentType.AADHAAR, "12345"));
    }

    @Test
    void acceptsValidPassport() {
        assertTrue(validator.isValidFormat(DocumentType.PASSPORT, "M1234567"));
    }

    @Test
    void rejectsMalformedPassport() {
        assertFalse(validator.isValidFormat(DocumentType.PASSPORT, "1234"));
    }
}
