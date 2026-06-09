package com.dainleaders.core.badge.command.handler;

import com.dainleaders.core.badge.stream.BadgeStreamProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class BadgeBulkIssueHandler {

    private final BadgeStreamProducer streamProducer;

    /**
     * 다량 배지 발급 BM 처리
     * recipients 목록 파싱 후 각각 앵커링 요청
     */
    public void handle(Map<String, String> message) {
        String ticketId = message.get("ticketId");
        String issuerId = message.get("issuerId");
        String badgeClassId = message.get("badgeClassId");
        String recipientsRaw = message.get("recipients"); // comma-separated

        log.info("다량 배지 발급 처리: ticketId={}", ticketId);

        // TODO: recipients 파싱, DB 저장, 유효성 검증 등 BM 처리
        List<String> recipients = List.of(recipientsRaw.split(","));

        for (String recipientId : recipients) {
            Map<String, String> anchorMessage = new HashMap<>();
            anchorMessage.put("ticketId", ticketId);
            anchorMessage.put("action", "ANCHOR_BADGE");
            anchorMessage.put("issuerId", issuerId);
            anchorMessage.put("recipientId", recipientId.trim());
            anchorMessage.put("badgeClassId", badgeClassId);

            streamProducer.produceAnchorRequest(anchorMessage);
        }

        log.info("다량 Anchor 요청 완료: ticketId={}, count={}", ticketId, recipients.size());
    }
}