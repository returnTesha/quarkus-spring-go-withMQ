package com.dainleaders.core.badge.domain;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class Badge {

    private String ticketId;
    private String issuerId;
    private String recipientId;
    private String badgeClassId;
    private String status;       // PENDING / PROCESSING / COMPLETED / FAILED
    private Instant requestedAt;
    private Instant completedAt;
}