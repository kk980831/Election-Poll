package com.electionpoll.auth.model;

/**
 * The only identity documents accepted for voter verification.
 * Indian residents typically use VOTER_ID, AADHAAR, or PAN.
 * NRIs (Non-Resident Indians) typically use PASSPORT + an NRI flag.
 */
public enum DocumentType {
    VOTER_ID,   // Election Commission of India EPIC number
    AADHAAR,    // UIDAI Aadhaar (never stored raw — hashed only)
    PAN,        // Income Tax PAN
    PASSPORT    // Indian passport — required path for NRIs
}
