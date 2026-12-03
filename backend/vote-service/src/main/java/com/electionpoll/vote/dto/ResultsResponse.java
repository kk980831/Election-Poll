package com.electionpoll.vote.dto;

import java.util.Map;

public class ResultsResponse {
    private String pollId;
    private String pollTitle;
    private int totalVotes;
    private Map<String, Long> tally;

    public ResultsResponse(String pollId, String pollTitle, int totalVotes, Map<String, Long> tally) {
        this.pollId = pollId;
        this.pollTitle = pollTitle;
        this.totalVotes = totalVotes;
        this.tally = tally;
    }

    public String getPollId() { return pollId; }
    public String getPollTitle() { return pollTitle; }
    public int getTotalVotes() { return totalVotes; }
    public Map<String, Long> getTally() { return tally; }
}
