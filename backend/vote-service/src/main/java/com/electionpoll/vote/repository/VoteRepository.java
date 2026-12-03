package com.electionpoll.vote.repository;

import com.electionpoll.vote.model.Vote;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface VoteRepository extends MongoRepository<Vote, String> {
    List<Vote> findByPollId(String pollId);
}
