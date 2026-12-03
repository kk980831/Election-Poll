package com.electionpoll.vote.service;

import com.electionpoll.vote.model.ParticipationRecord;
import com.electionpoll.vote.model.Poll;
import com.electionpoll.vote.model.Vote;
import com.electionpoll.vote.repository.ParticipationRepository;
import com.electionpoll.vote.repository.PollRepository;
import com.electionpoll.vote.repository.VoteRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class VoteCastingService {

    private final PollRepository pollRepository;
    private final VoteRepository voteRepository;
    private final ParticipationRepository participationRepository;
    private final BallotEncryptionService encryptionService;

    public VoteCastingService(PollRepository pollRepository,
                               VoteRepository voteRepository,
                               ParticipationRepository participationRepository,
                               BallotEncryptionService encryptionService) {
        this.pollRepository = pollRepository;
        this.voteRepository = voteRepository;
        this.participationRepository = participationRepository;
        this.encryptionService = encryptionService;
    }

    public static class VoteCastingException extends RuntimeException {
        public VoteCastingException(String message) { super(message); }
    }

    /**
     * @param voterId the subject claim from the verified JWT (auth-service) — never a raw document number
     */
    public void castVote(String pollId, String voterId, String choice) {
        Poll poll = pollRepository.findById(pollId)
            .orElseThrow(() -> new VoteCastingException("Poll not found"));

        Instant now = Instant.now();
        if (now.isBefore(poll.getOpensAt()) || now.isAfter(poll.getClosesAt())) {
            throw new VoteCastingException("This poll is not currently open");
        }
        if (!poll.getCandidateOptions().contains(choice)) {
            throw new VoteCastingException("Invalid choice for this poll");
        }

        // Record participation FIRST — the unique index is the real
        // enforcement point; if this insert fails, we never touch the vote.
        ParticipationRecord participation = new ParticipationRecord();
        participation.setPollId(pollId);
        participation.setVoterId(voterId);
        participation.setVotedAt(now);

        try {
            participationRepository.save(participation);
        } catch (DuplicateKeyException e) {
            throw new VoteCastingException("A vote has already been recorded for this poll");
        }

        BallotEncryptionService.EncryptedBallot encrypted = encryptionService.encrypt(choice);

        Vote vote = new Vote();
        vote.setPollId(pollId);
        vote.setEncryptedChoice(encrypted.ciphertext());
        vote.setWrappedDataKey(encrypted.wrappedDataKey());
        vote.setNonce(encrypted.nonce());
        vote.setCastAt(now);
        voteRepository.save(vote);
    }
}
