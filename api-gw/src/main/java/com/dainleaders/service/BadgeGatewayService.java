package com.dainleaders.service;

import com.dainleaders.dto.request.BadgeBulkIssueRequest;
import com.dainleaders.dto.request.BadgeIssueRequest;
import com.dainleaders.stream.RedisStreamProducer;
import com.dainleaders.util.TsidGenerator;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@ApplicationScoped
public class BadgeGatewayService {

    @Inject
    RedisStreamProducer producer;

    @Inject
    TsidGenerator tsidGenerator;

    /** 단일 발급 → Redis Streams produce */
    public String issueRequest(BadgeIssueRequest req) {
        String ticketId = tsidGenerator.generate();

        Map<String, String> message = new HashMap<>();
        message.put("ticketId", ticketId);
        message.put("action", "ISSUE_BADGE");
        message.put("issuerId", req.getIssuerId());
        message.put("recipientId", req.getRecipientId());
        message.put("badgeClassId", req.getBadgeClassId());
        message.put("requestedAt", Instant.now().toString());

        producer.produce(message);
        return ticketId;
    }

    /** 다량 발급 → Redis Streams produce */
    public String bulkIssueRequest(BadgeBulkIssueRequest req) {
        String ticketId = tsidGenerator.generate();

        Map<String, String> message = new HashMap<>();
        message.put("ticketId", ticketId);
        message.put("action", "ISSUE_BADGE_BULK");
        message.put("issuerId", req.getIssuerId());
        message.put("badgeClassId", req.getBadgeClassId());
        message.put("recipients", req.getRecipients());
        message.put("requestedAt", Instant.now().toString());

        producer.produce(message);
        return ticketId;
    }
}