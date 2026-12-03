package com.electionpoll.auth.service;

import com.electionpoll.auth.model.DocumentType;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

/**
 * Validates the SHAPE of a document number (checksum/regex), not whether it
 * belongs to a real, living person — that requires the real provider
 * integrations described in the README (UIDAI, ECI, NSDL, Passport Seva /
 * DigiLocker). Treat this as a first-line filter, not authentication.
 */
@Component
public class DocumentFormatValidator {

    private static final Pattern PAN_PATTERN = Pattern.compile("^[A-Z]{5}[0-9]{4}[A-Z]$");
    private static final Pattern VOTER_ID_PATTERN = Pattern.compile("^[A-Z]{3}[0-9]{7}$");
    private static final Pattern PASSPORT_PATTERN = Pattern.compile("^[A-PR-WYa-pr-wy][1-9]\\d\\s?\\d{4}[1-9]$");

    // Verhoeff algorithm tables — the checksum scheme Aadhaar numbers use.
    private static final int[][] D = {
        {0,1,2,3,4,5,6,7,8,9},{1,2,3,4,0,6,7,8,9,5},{2,3,4,0,1,7,8,9,5,6},
        {3,4,0,1,2,8,9,5,6,7},{4,0,1,2,3,9,5,6,7,8},{5,9,8,7,6,0,4,3,2,1},
        {6,5,9,8,7,1,0,4,3,2},{7,6,5,9,8,2,1,0,4,3},{8,7,6,5,9,3,2,1,0,4},
        {9,8,7,6,5,4,3,2,1,0}
    };
    private static final int[][] P = {
        {0,1,2,3,4,5,6,7,8,9},{1,5,7,6,2,8,3,0,9,4},{5,8,0,3,7,9,6,1,4,2},
        {8,9,1,6,0,4,3,5,2,7},{9,4,5,3,1,2,6,8,7,0},{4,2,8,6,5,7,3,9,0,1},
        {2,7,9,3,8,0,6,4,1,5},{7,0,4,6,9,1,3,2,5,8}
    };

    public boolean isValidFormat(DocumentType type, String number) {
        String normalized = number.trim().replace(" ", "").toUpperCase();
        return switch (type) {
            case PAN -> PAN_PATTERN.matcher(normalized).matches();
            case VOTER_ID -> VOTER_ID_PATTERN.matcher(normalized).matches();
            case PASSPORT -> PASSPORT_PATTERN.matcher(number.trim()).matches();
            case AADHAAR -> normalized.matches("^\\d{12}$") && isValidVerhoeff(normalized);
        };
    }

    public String normalize(DocumentType type, String number) {
        return switch (type) {
            case PASSPORT -> number.trim().toUpperCase();
            default -> number.trim().replace(" ", "").toUpperCase();
        };
    }

    private boolean isValidVerhoeff(String digitsStr) {
        int[] digits = digitsStr.chars().map(c -> c - '0').toArray();
        int c = 0;
        int length = digits.length;
        for (int i = 0; i < length; i++) {
            c = D[c][P[i % 8][digits[length - i - 1]]];
        }
        return c == 0;
    }
}
