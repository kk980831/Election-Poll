package com.electionpoll.vote.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document(collection = "polls")
public class Poll {

    @Id
    private String id;
    private String title;
    private String description;
    private List<String> candidateOptions; // e.g. candidate/party names or "Yes"/"No"
    private Instant opensAt;
    private Instant closesAt;
    private boolean nriEligible; // whether NRIs (passport-verified) may vote in this poll

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<String> getCandidateOptions() { return candidateOptions; }
    public void setCandidateOptions(List<String> candidateOptions) { this.candidateOptions = candidateOptions; }

    public Instant getOpensAt() { return opensAt; }
    public void setOpensAt(Instant opensAt) { this.opensAt = opensAt; }

    public Instant getClosesAt() { return closesAt; }
    public void setClosesAt(Instant closesAt) { this.closesAt = closesAt; }

    public boolean isNriEligible() { return nriEligible; }
    public void setNriEligible(boolean nriEligible) { this.nriEligible = nriEligible; }
}
