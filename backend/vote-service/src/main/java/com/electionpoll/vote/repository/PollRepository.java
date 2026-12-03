package com.electionpoll.vote.repository;

import com.electionpoll.vote.model.Poll;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PollRepository extends MongoRepository<Poll, String> {
}
