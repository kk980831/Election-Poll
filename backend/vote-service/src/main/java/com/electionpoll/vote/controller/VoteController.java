package com.electionpoll.vote.controller;

import com.electionpoll.vote.dto.CastVoteRequest;
import com.electionpoll.vote.dto.VoteStatusResponse;
import com.electionpoll.vote.repository.ParticipationRepository;
import com.electionpoll.vote.service.VoteCastingService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/votes")
public class VoteController {

    private final VoteCastingService voteCastingService;
    private final ParticipationRepository participationRepository;

    public VoteController(VoteCastingService voteCastingService,
                           ParticipationRepository participationRepository) {
        this.voteCastingService = voteCastingService;
        this.participationRepository = participationRepository;
    }

    @PostMapping("/{pollId}")
    public void castVote(@PathVariable String pollId,
                          @Valid @RequestBody CastVoteRequest request,
                          Authentication authentication) {
        String voterId = (String) authentication.getPrincipal(); // set by JwtAuthFilter from the JWT subject
        voteCastingService.castVote(pollId, voterId, request.getChoice());
    }

    /** Lets the frontend show "already voted" without attempting a vote and hitting the duplicate error. */
    @GetMapping("/{pollId}/status")
    public VoteStatusResponse getStatus(@PathVariable String pollId, Authentication authentication) {
        String voterId = (String) authentication.getPrincipal();
        boolean hasVoted = participationRepository.existsByPollIdAndVoterId(pollId, voterId);
        return new VoteStatusResponse(hasVoted);
    }
}
