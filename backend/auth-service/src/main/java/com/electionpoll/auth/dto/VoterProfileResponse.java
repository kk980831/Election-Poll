package com.electionpoll.auth.dto;

import com.electionpoll.auth.model.DocumentType;
import com.electionpoll.auth.model.Voter;

import java.time.Instant;

public class VoterProfileResponse {
    private String voterId;
    private DocumentType documentType;
    private boolean isNri;
    private String countryOfResidence;
    private String status;
    private Instant registeredAt;

    public static VoterProfileResponse from(Voter voter) {
        VoterProfileResponse dto = new VoterProfileResponse();
        dto.voterId = voter.getId();
        dto.documentType = voter.getDocumentType();
        dto.isNri = voter.isNri();
        dto.countryOfResidence = voter.getCountryOfResidence();
        dto.status = voter.getStatus().name();
        dto.registeredAt = voter.getRegisteredAt();
        return dto;
    }

    public String getVoterId() { return voterId; }
    public DocumentType getDocumentType() { return documentType; }
    public boolean isNri() { return isNri; }
    public String getCountryOfResidence() { return countryOfResidence; }
    public String getStatus() { return status; }
    public Instant getRegisteredAt() { return registeredAt; }
}
