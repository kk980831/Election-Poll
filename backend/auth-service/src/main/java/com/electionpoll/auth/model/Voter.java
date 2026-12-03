package com.electionpoll.auth.model;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * A registered voter. Note what is deliberately ABSENT: no raw Aadhaar/PAN
 * /Voter-ID/passport number, no name-to-document linkage beyond the hash.
 * `documentHash` = SHA-256(documentType + normalizedNumber + PEPPER), so
 * even two voters who both know their own number can't reverse anyone
 * else's from a DB dump, and the same physical document can never register
 * twice (unique index below).
 */
@Document(collection = "voters")
@CompoundIndexes({
    @CompoundIndex(name = "unique_document", def = "{'documentType': 1, 'documentHash': 1}", unique = true)
})
public class Voter {

    @Id
    private String id;

    private DocumentType documentType;

    @Indexed
    private String documentHash;

    private boolean isNri;

    private String countryOfResidence; // populated for NRI voters, for constituency routing

    private VerificationStatus status;

    private int failedVerificationAttempts;

    @CreatedDate
    private Instant registeredAt;

    public enum VerificationStatus { PENDING, VERIFIED, LOCKED, REJECTED }

    // --- getters/setters ---

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public DocumentType getDocumentType() { return documentType; }
    public void setDocumentType(DocumentType documentType) { this.documentType = documentType; }

    public String getDocumentHash() { return documentHash; }
    public void setDocumentHash(String documentHash) { this.documentHash = documentHash; }

    public boolean isNri() { return isNri; }
    public void setNri(boolean nri) { isNri = nri; }

    public String getCountryOfResidence() { return countryOfResidence; }
    public void setCountryOfResidence(String countryOfResidence) { this.countryOfResidence = countryOfResidence; }

    public VerificationStatus getStatus() { return status; }
    public void setStatus(VerificationStatus status) { this.status = status; }

    public int getFailedVerificationAttempts() { return failedVerificationAttempts; }
    public void setFailedVerificationAttempts(int failedVerificationAttempts) {
        this.failedVerificationAttempts = failedVerificationAttempts;
    }

    public Instant getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(Instant registeredAt) { this.registeredAt = registeredAt; }
}
