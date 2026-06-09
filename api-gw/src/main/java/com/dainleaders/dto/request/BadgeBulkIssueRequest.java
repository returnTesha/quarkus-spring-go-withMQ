package com.dainleaders.dto.request;

import lombok.Data;

@Data
public class BadgeBulkIssueRequest {
    private String issuerId;
    private String badgeClassId;
    private String recipients; // comma-separated
}