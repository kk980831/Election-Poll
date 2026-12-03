package com.electionpoll.auth.controller;

import com.electionpoll.auth.dto.AuthResponse;
import com.electionpoll.auth.dto.RefreshRequest;
import com.electionpoll.auth.dto.RegisterRequest;
import com.electionpoll.auth.dto.VoterProfileResponse;
import com.electionpoll.auth.service.IdentityVerificationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final IdentityVerificationService verificationService;

    public AuthController(IdentityVerificationService verificationService) {
        this.verificationService = verificationService;
    }

    /**
     * Registers + verifies a voter in one step using exactly one of the four
     * accepted documents, and issues JWTs on success. NRIs must pass
     * isNri=true and documentType=PASSPORT with countryOfResidence set.
     */
    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request, HttpServletRequest httpRequest) {
        return verificationService.register(request, clientIp(httpRequest));
    }

    /** Exchanges a refresh token for a new access + refresh token pair. */
    @PostMapping("/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return verificationService.refresh(request.getRefreshToken());
    }

    /** Returns the signed-in voter's own non-sensitive profile. Requires a valid access token. */
    @GetMapping("/me")
    public VoterProfileResponse me(Authentication authentication) {
        String voterId = (String) authentication.getPrincipal();
        return VoterProfileResponse.from(verificationService.getProfile(voterId));
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        return (forwarded != null && !forwarded.isBlank()) ? forwarded.split(",")[0].trim() : request.getRemoteAddr();
    }
}
