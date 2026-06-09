package com.dainleaders.core.badge.command.handler;

import com.dainleaders.core.badge.stream.BadgeStreamProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class BadgeIssueHandler {

    private final BadgeStreamProducer streamProducer;

    /**
     * 단일 배지 발급 BM 처리
     * 1. BM 처리 (유효성 검증, DB 저장 등)
     * 2. Go(core-anchor)로 앵커링 요청 produce
     */
    public void handle(Map<String, String> message) {
        String ticketId = message.get("ticketId");
        String issuerId = message.get("issuerId");
        String recipientId = message.get("recipientId");
        String badgeClassId = message.get("badgeClassId");

        log.info("단일 배지 발급 처리: ticketId={}", ticketId);

        // TODO: DB 저장, 유효성 검증 등 BM 처리

        // Go(core-anchor)로 앵커링 요청
        Map<String, String> anchorMessage = new HashMap<>();
        anchorMessage.put("ticketId", ticketId);
        anchorMessage.put("action", "ANCHOR_BADGE");
        anchorMessage.put("issuerId", issuerId);
        anchorMessage.put("recipientId", recipientId);
        anchorMessage.put("badgeClassId", badgeClassId);

        streamProducer.produceAnchorRequest(anchorMessage);
        log.info("Anchor 요청 완료: ticketId={}", ticketId);
    }
}