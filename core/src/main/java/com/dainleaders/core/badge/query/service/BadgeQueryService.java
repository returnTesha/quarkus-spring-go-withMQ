package com.dainleaders.core.badge.query.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class BadgeQueryService {

    /**
     * ticketId로 배지 조회
     * TODO: DB 연동 후 실제 조회
     */
    public Map<String, String> findByTicketId(String ticketId) {
        // stub
        return Map.of(
                "ticketId", ticketId,
                "status", "PENDING"
        );
    }

    /**
     * 발급 상태 조회
     * TODO: DB 연동 후 실제 조회
     */
    public Map<String, String> getStatus(String ticketId) {
        // stub
        return Map.of(
                "ticketId", ticketId,
                "status", "PENDING",
                "message", "처리 중입니다."
        );
    }
}