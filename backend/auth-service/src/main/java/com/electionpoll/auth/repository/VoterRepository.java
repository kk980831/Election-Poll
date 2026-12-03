package com.electionpoll.auth.repository;

import com.electionpoll.auth.model.DocumentType;
import com.electionpoll.auth.model.Voter;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface VoterRepository extends MongoRepository<Voter, String> {
    Optional<Voter> findByDocumentTypeAndDocumentHash(DocumentType documentType, String documentHash);
}
