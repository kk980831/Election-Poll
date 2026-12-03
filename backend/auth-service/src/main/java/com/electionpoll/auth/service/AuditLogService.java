package com.electionpoll.auth.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;

/**
 * Append-only, structured audit trail. In production this writes to a
 * write-once destination (CloudWatch Logs with a subscription filter into
 * an S3 bucket with Object Lock) so even an attacker with DB access can't
 * quietly cover their tracks. Never logs raw document numbers or JWTs.
 */
@Service
public class AuditLogService {

    private static final Logger AUDIT = LoggerFactory.getLogger("AUDIT");

    public void log(String eventType, String voterId, String documentType, String requestIp) {
        AUDIT.info("event={} ts={} voterId={} documentType={} ip={}",
            eventType, Instant.now(), voterId, documentType, requestIp);
    }
}
