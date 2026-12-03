package com.electionpoll.vote.dto;

public class VoteStatusResponse {
    private boolean hasVoted;

    public VoteStatusResponse(boolean hasVoted) { this.hasVoted = hasVoted; }

    public boolean isHasVoted() { return hasVoted; }
}
