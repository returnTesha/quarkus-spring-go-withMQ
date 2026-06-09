package com.dainleaders.core.badge.query.controller;

import com.dainleaders.core.badge.query.service.BadgeQueryService;
import com.dainleaders.core.badge.query.service.BadgeVerifyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/badges")
@RequiredArgsConstructor
public class BadgeQueryController {

    private final BadgeQueryService queryService;
    private final BadgeVerifyService verifyService;

    /**
     * 배지 조회 (Quarkus HTTP → Spring → DB)
     */
    @GetMapping("/{ticketId}")
    public ResponseEntity<?> getBadge(@PathVariable String ticketId) {
        log.info("배지 조회: ticketId={}", ticketId);
        return ResponseEntity.ok(queryService.findByTicketId(ticketId));
    }

    /**
     * 발급 상태 조회 (CPS 폴링용)
     */
    @GetMapping("/{ticketId}/status")
    public ResponseEntity<?> getStatus(@PathVariable String ticketId) {
        log.info("상태 조회: ticketId={}", ticketId);
        return ResponseEntity.ok(queryService.getStatus(ticketId));
    }

    /**
     * 배지 검증 (Quarkus HTTP → Spring → Go HTTP)
     * Go(core-anchor)가 Polygon에서 검증
     */
    @GetMapping("/{badgeId}/verify")
    public ResponseEntity<?> verify(@PathVariable String badgeId) {
        log.info("배지 검증 요청: badgeId={}", badgeId);
        return ResponseEntity.ok(verifyService.verify(badgeId));
    }
}