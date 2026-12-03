package com.electionpoll.vote.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * A cast ballot. Deliberately has NO voterId field — it is not linkable back
 * to the voter who cast it. Duplicate-voting prevention happens via a
 * *separate* ParticipationRecord (see that class), so you can prove someone
 * voted once without anyone — including platform operators — being able to
 * see how a specific voter voted.
 */
@Document(collection = "votes")
public class Vote {

    @Id
    private String id;
    private String pollId;
    private byte[] encryptedChoice;   // AES-256-GCM ciphertext of the selected option
    private byte[] wrappedDataKey;    // the AES data key, wrapped by AWS KMS CMK
    private byte[] nonce;             // GCM nonce, unique per encryption
    private Instant castAt;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getPollId() { return pollId; }
    public void setPollId(String pollId) { this.pollId = pollId; }

    public byte[] getEncryptedChoice() { return encryptedChoice; }
    public void setEncryptedChoice(byte[] encryptedChoice) { this.encryptedChoice = encryptedChoice; }

    public byte[] getWrappedDataKey() { return wrappedDataKey; }
    public void setWrappedDataKey(byte[] wrappedDataKey) { this.wrappedDataKey = wrappedDataKey; }

    public byte[] getNonce() { return nonce; }
    public void setNonce(byte[] nonce) { this.nonce = nonce; }

    public Instant getCastAt() { return castAt; }
    public void setCastAt(Instant castAt) { this.castAt = castAt; }
}
