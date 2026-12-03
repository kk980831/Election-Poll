package com.electionpoll.vote.controller;

import com.electionpoll.vote.dto.ResultsResponse;
import com.electionpoll.vote.model.Poll;
import com.electionpoll.vote.repository.PollRepository;
import com.electionpoll.vote.service.TallyService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/polls")
public class PollController {

    private final PollRepository pollRepository;
    private final TallyService tallyService;
    private final String adminKey;

    public PollController(PollRepository pollRepository,
                           TallyService tallyService,
                           @Value("${security.admin-key}") String adminKey) {
        this.pollRepository = pollRepository;
        this.tallyService = tallyService;
        this.adminKey = adminKey;
    }

    @GetMapping
    public List<Poll> listPolls() {
        return pollRepository.findAll();
    }

    @GetMapping("/{id}")
    public Poll getPoll(@PathVariable String id) {
        return pollRepository.findById(id).orElseThrow();
    }

    /**
     * Admin-only: creates a poll. Protected by a shared X-Admin-Key header
     * rather than a JWT role claim for simplicity — swap for proper RBAC
     * (an "admin" claim issued only to election officials) before production.
     */
    @PostMapping
    public Poll createPoll(@RequestHeader("X-Admin-Key") String providedKey,
                            @RequestBody Poll poll,
                            HttpServletResponse response) {
        requireAdmin(providedKey, response);
        return pollRepository.save(poll);
    }

    /**
     * Admin-only: decrypts and tallies every ballot cast in this poll. Each
     * call makes one AWS KMS Decrypt request per vote, all logged in
     * CloudTrail. In production, also enforce that the poll has closed.
     */
    @GetMapping("/{id}/results")
    public ResultsResponse getResults(@PathVariable String id,
                                       @RequestHeader("X-Admin-Key") String providedKey,
                                       HttpServletResponse response) {
        requireAdmin(providedKey, response);
        return tallyService.tally(id);
    }

    private void requireAdmin(String providedKey, HttpServletResponse response) {
        if (adminKey == null || adminKey.isBlank() || !adminKey.equals(providedKey)) {
            throw new SecurityException("Invalid admin key");
        }
    }
}
