package com.electionpoll.vote.dto;

import jakarta.validation.constraints.NotBlank;

public class CastVoteRequest {

    @NotBlank
    private String choice;

    public String getChoice() { return choice; }
    public void setChoice(String choice) { this.choice = choice; }
}
