package com.electionpoll.vote.service;

import com.electionpoll.vote.model.ParticipationRecord;
import com.electionpoll.vote.model.Poll;
import com.electionpoll.vote.repository.ParticipationRepository;
import com.electionpoll.vote.repository.PollRepository;
import com.electionpoll.vote.repository.VoteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VoteCastingServiceTest {

    @Mock PollRepository pollRepository;
    @Mock VoteRepository voteRepository;
    @Mock ParticipationRepository participationRepository;
    @Mock BallotEncryptionService encryptionService;

    VoteCastingService service;

    @BeforeEach
    void setUp() {
        service = new VoteCastingService(pollRepository, voteRepository, participationRepository, encryptionService);
    }

    private Poll openPoll() {
        Poll poll = new Poll();
        poll.setId("poll-1");
        poll.setCandidateOptions(List.of("A", "B"));
        poll.setOpensAt(Instant.now().minus(1, ChronoUnit.HOURS));
        poll.setClosesAt(Instant.now().plus(1, ChronoUnit.HOURS));
        return poll;
    }

    @Test
    void rejectsVoteForUnknownPoll() {
        when(pollRepository.findById("missing")).thenReturn(Optional.empty());
        assertThrows(VoteCastingService.VoteCastingException.class,
            () -> service.castVote("missing", "voter-1", "A"));
    }

    @Test
    void rejectsVoteWhenPollNotYetOpen() {
        Poll poll = openPoll();
        poll.setOpensAt(Instant.now().plus(1, ChronoUnit.HOURS));
        when(pollRepository.findById("poll-1")).thenReturn(Optional.of(poll));

        assertThrows(VoteCastingService.VoteCastingException.class,
            () -> service.castVote("poll-1", "voter-1", "A"));
        verifyNoInteractions(participationRepository, voteRepository, encryptionService);
    }

    @Test
    void rejectsVoteWhenPollClosed() {
        Poll poll = openPoll();
        poll.setClosesAt(Instant.now().minus(1, ChronoUnit.HOURS));
        when(pollRepository.findById("poll-1")).thenReturn(Optional.of(poll));

        assertThrows(VoteCastingService.VoteCastingException.class,
            () -> service.castVote("poll-1", "voter-1", "A"));
    }

    @Test
    void rejectsChoiceNotInCandidateOptions() {
        when(pollRepository.findById("poll-1")).thenReturn(Optional.of(openPoll()));

        assertThrows(VoteCastingService.VoteCastingException.class,
            () -> service.castVote("poll-1", "voter-1", "Not a real option"));
        verifyNoInteractions(participationRepository, voteRepository, encryptionService);
    }

    @Test
    void rejectsSecondVoteFromSameVoter() {
        when(pollRepository.findById("poll-1")).thenReturn(Optional.of(openPoll()));
        when(participationRepository.save(any(ParticipationRecord.class)))
            .thenThrow(new DuplicateKeyException("duplicate (pollId, voterId)"));

        assertThrows(VoteCastingService.VoteCastingException.class,
            () -> service.castVote("poll-1", "voter-1", "A"));

        // The duplicate must be caught BEFORE the ballot is ever encrypted or stored.
        verifyNoInteractions(encryptionService, voteRepository);
    }

    @Test
    void castsAndEncryptsValidVoteExactlyOnce() {
        when(pollRepository.findById("poll-1")).thenReturn(Optional.of(openPoll()));
        when(participationRepository.save(any(ParticipationRecord.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));
        when(encryptionService.encrypt("A"))
            .thenReturn(new BallotEncryptionService.EncryptedBallot(
                new byte[]{1, 2, 3}, new byte[]{4, 5, 6}, new byte[]{7, 8, 9}));

        service.castVote("poll-1", "voter-1", "A");

        verify(voteRepository, times(1)).save(any());
        verify(participationRepository, times(1)).save(any());
    }
}
