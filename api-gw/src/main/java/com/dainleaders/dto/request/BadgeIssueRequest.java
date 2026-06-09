package com.dainleaders.dto.request;

import lombok.Data;

@Data
public class BadgeIssueRequest {
    private String issuerId;
    private String recipientId;
    private String badgeClassId;
    private Object payload;
}