package com.electionpoll.auth.dto;

import com.electionpoll.auth.model.DocumentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class RegisterRequest {

    @NotNull(message = "documentType is required (VOTER_ID, AADHAAR, PAN, or PASSPORT)")
    private DocumentType documentType;

    @NotBlank(message = "documentNumber is required")
    private String documentNumber; // raw value — used once for verification, never persisted

    private boolean isNri;

    private String countryOfResidence; // required if isNri = true, validated in service layer

    public DocumentType getDocumentType() { return documentType; }
    public void setDocumentType(DocumentType documentType) { this.documentType = documentType; }

    public String getDocumentNumber() { return documentNumber; }
    public void setDocumentNumber(String documentNumber) { this.documentNumber = documentNumber; }

    public boolean isNri() { return isNri; }
    public void setNri(boolean nri) { isNri = nri; }

    public String getCountryOfResidence() { return countryOfResidence; }
    public void setCountryOfResidence(String countryOfResidence) { this.countryOfResidence = countryOfResidence; }
}
