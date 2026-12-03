package com.electionpoll.vote.repository;

import com.electionpoll.vote.model.ParticipationRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ParticipationRepository extends MongoRepository<ParticipationRecord, String> {
    boolean existsByPollIdAndVoterId(String pollId, String voterId);
}
