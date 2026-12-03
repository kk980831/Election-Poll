package com.electionpoll.vote.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * Records only THAT a voter voted in a poll, never WHAT they voted for.
 * The unique compound index below is what makes double-voting fail at the
 * database layer — a duplicate insert throws DuplicateKeyException even if
 * every application-level check were somehow bypassed.
 */
@Document(collection = "participation_records")
@CompoundIndexes({
    @CompoundIndex(name = "one_vote_per_poll", def = "{'pollId': 1, 'voterId': 1}", unique = true)
})
public class ParticipationRecord {

    @Id
    private String id;
    private String pollId;
    private String voterId; // subject claim from the auth-service JWT — no document data here
    private Instant votedAt;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getPollId() { return pollId; }
    public void setPollId(String pollId) { this.pollId = pollId; }

    public String getVoterId() { return voterId; }
    public void setVoterId(String voterId) { this.voterId = voterId; }

    public Instant getVotedAt() { return votedAt; }
    public void setVotedAt(Instant votedAt) { this.votedAt = votedAt; }
}
