package com.electionpoll.vote.service;

import com.electionpoll.vote.dto.ResultsResponse;
import com.electionpoll.vote.model.Poll;
import com.electionpoll.vote.model.Vote;
import com.electionpoll.vote.repository.PollRepository;
import com.electionpoll.vote.repository.VoteRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Decrypts every ballot for a poll and counts them. This is the ONE place
 * in the system that ever sees plaintext vote content, and every call here
 * triggers a real AWS KMS Decrypt call per ballot — which lands in
 * CloudTrail, so a tally run is independently auditable after the fact.
 * In production, gate this behind a real admin role (not just a shared
 * key) and ideally require it to run only after a poll's closesAt.
 */
@Service
public class TallyService {

    private final PollRepository pollRepository;
    private final VoteRepository voteRepository;
    private final BallotEncryptionService encryptionService;

    public TallyService(PollRepository pollRepository,
                         VoteRepository voteRepository,
                         BallotEncryptionService encryptionService) {
        this.pollRepository = pollRepository;
        this.voteRepository = voteRepository;
        this.encryptionService = encryptionService;
    }

    public ResultsResponse tally(String pollId) {
        Poll poll = pollRepository.findById(pollId)
            .orElseThrow(() -> new IllegalArgumentException("Poll not found"));

        Map<String, Long> counts = new LinkedHashMap<>();
        for (String option : poll.getCandidateOptions()) {
            counts.put(option, 0L);
        }

        List<Vote> votes = voteRepository.findByPollId(pollId);
        for (Vote vote : votes) {
            String choice = encryptionService.decrypt(vote.getEncryptedChoice(), vote.getWrappedDataKey(), vote.getNonce());
            counts.merge(choice, 1L, Long::sum);
        }

        return new ResultsResponse(poll.getId(), poll.getTitle(), votes.size(), counts);
    }
}
