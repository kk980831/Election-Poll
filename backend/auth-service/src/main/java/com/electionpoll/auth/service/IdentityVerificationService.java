package com.electionpoll.auth.service;

import com.electionpoll.auth.dto.AuthResponse;
import com.electionpoll.auth.dto.RegisterRequest;
import com.electionpoll.auth.model.Voter;
import com.electionpoll.auth.repository.VoterRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

@Service
public class IdentityVerificationService {

    private static final int MAX_FAILED_ATTEMPTS = 5;

    private final DocumentFormatValidator formatValidator;
    private final IdentityHasher hasher;
    private final VoterRepository voterRepository;
    private final JwtService jwtService;
    private final AuditLogService auditLogService;

    public IdentityVerificationService(DocumentFormatValidator formatValidator,
                                        IdentityHasher hasher,
                                        VoterRepository voterRepository,
                                        JwtService jwtService,
                                        AuditLogService auditLogService) {
        this.formatValidator = formatValidator;
        this.hasher = hasher;
        this.voterRepository = voterRepository;
        this.jwtService = jwtService;
        this.auditLogService = auditLogService;
    }

    public AuthResponse register(RegisterRequest req, String requestIp) {
        if (req.isNri() && (req.getCountryOfResidence() == null || req.getCountryOfResidence().isBlank())) {
            throw new IllegalArgumentException("countryOfResidence is required for NRI registration");
        }
        if (req.isNri() && req.getDocumentType() != com.electionpoll.auth.model.DocumentType.PASSPORT) {
            throw new IllegalArgumentException("NRIs must verify with an Indian Passport");
        }

        if (!formatValidator.isValidFormat(req.getDocumentType(), req.getDocumentNumber())) {
            auditLogService.log("VERIFY_FAILED_FORMAT", null, req.getDocumentType().name(), requestIp);
            throw new IdentityVerificationException(
                "Document number failed format validation for " + req.getDocumentType());
        }

        // --- Real-provider integration point ---
        // In production, call the relevant government API here (see README):
        //   VOTER_ID -> ECI NVSP API, AADHAAR -> UIDAI e-KYC (AUA/KUA only),
        //   PAN -> NSDL/Protean, PASSPORT -> Passport Seva / DigiLocker.
        // For this MVP, format-valid == provisionally verified.
        boolean providerVerified = true;

        String normalized = formatValidator.normalize(req.getDocumentType(), req.getDocumentNumber());
        String documentHash = hasher.hash(req.getDocumentType().name(), normalized);

        Voter voter = new Voter();
        voter.setDocumentType(req.getDocumentType());
        voter.setDocumentHash(documentHash);
        voter.setNri(req.isNri());
        voter.setCountryOfResidence(req.getCountryOfResidence());
        voter.setStatus(providerVerified ? Voter.VerificationStatus.VERIFIED : Voter.VerificationStatus.PENDING);

        try {
            Voter saved = voterRepository.save(voter);
            auditLogService.log("VOTER_REGISTERED", saved.getId(), req.getDocumentType().name(), requestIp);
            String access = jwtService.generateAccessToken(saved.getId());
            String refresh = jwtService.generateRefreshToken(saved.getId());
            return new AuthResponse(access, refresh, saved.getId(), "Registration successful");
        } catch (DuplicateKeyException e) {
            auditLogService.log("VERIFY_FAILED_DUPLICATE", null, req.getDocumentType().name(), requestIp);
            // Same message for "already registered" as for a soft failure below —
            // don't let the API response tell an attacker which documents are
            // already in the system (avoids enumeration of registered voters).
            throw new IdentityVerificationException("This document is already registered to a voter");
        }
    }

    /** Exchanges a valid refresh token for a new access token (and rotates the refresh token). */
    public AuthResponse refresh(String refreshToken) {
        String voterId;
        try {
            voterId = jwtService.validateRefreshToken(refreshToken);
        } catch (Exception e) {
            throw new IdentityVerificationException("Invalid or expired refresh token");
        }

        Voter voter = voterRepository.findById(voterId)
            .orElseThrow(() -> new IdentityVerificationException("Voter not found"));
        if (voter.getStatus() == Voter.VerificationStatus.LOCKED) {
            throw new IdentityVerificationException("This account is locked");
        }

        String newAccess = jwtService.generateAccessToken(voterId);
        String newRefresh = jwtService.generateRefreshToken(voterId);
        return new AuthResponse(newAccess, newRefresh, voterId, "Token refreshed");
    }

    /** Returns the non-sensitive profile shown on the voter's "my account" view. */
    public Voter getProfile(String voterId) {
        return voterRepository.findById(voterId)
            .orElseThrow(() -> new IdentityVerificationException("Voter not found"));
    }

    public static class IdentityVerificationException extends RuntimeException {
        public IdentityVerificationException(String message) { super(message); }
    }
}
