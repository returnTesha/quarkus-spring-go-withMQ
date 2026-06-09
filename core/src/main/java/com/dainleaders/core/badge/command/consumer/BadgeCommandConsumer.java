package com.dainleaders.core.badge.command.consumer;

import com.dainleaders.core.badge.command.handler.BadgeBulkIssueHandler;
import com.dainleaders.core.badge.command.handler.BadgeIssueHandler;
import com.dainleaders.core.common.config.RedisStreamConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Range;
import org.springframework.data.redis.connection.stream.*;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@EnableScheduling
@RequiredArgsConstructor
public class BadgeCommandConsumer {

    private final RedisTemplate<String, String> redisTemplate;
    private final BadgeIssueHandler issueHandler;
    private final BadgeBulkIssueHandler bulkIssueHandler;

    /**
     * Quarkus → Spring MQ consume
     * XREADGROUP으로 읽고 처리 완료 시 XACK
     * PEL: 처리 중 서버 죽어도 메시지 유실 없음
     */
    @Scheduled(fixedDelay = 1000)
    public void consume() {
        try {
            List<MapRecord<String, Object, Object>> records = redisTemplate.opsForStream().read(
                    Consumer.from(RedisStreamConfig.GROUP_ISSUANCE, RedisStreamConfig.CONSUMER_NAME),
                    StreamReadOptions.empty().count(1).block(Duration.ofMillis(2000)),
                    StreamOffset.create(RedisStreamConfig.STREAM_ISSUANCE, ReadOffset.lastConsumed())
            );

            if (records == null || records.isEmpty()) return;

            for (MapRecord<String, Object, Object> record : records) {
                try {
                    Map<String, String> message = (Map) record.getValue();
                    String action = message.get("action");

                    log.info("MQ consume: action={}, id={}", action, record.getId());

                    switch (action) {
                        case "ISSUE_BADGE"      -> issueHandler.handle(message);
                        case "ISSUE_BADGE_BULK" -> bulkIssueHandler.handle(message);
                        default -> log.warn("알 수 없는 action: {}", action);
                    }

                    // 처리 완료 → XACK (PEL에서 제거)
                    redisTemplate.opsForStream().acknowledge(
                            RedisStreamConfig.STREAM_ISSUANCE,
                            RedisStreamConfig.GROUP_ISSUANCE,
                            record.getId()
                    );

                } catch (Exception e) {
                    log.error("메시지 처리 실패: id={}, error={}", record.getId(), e.getMessage());
                    // XACK 안 함 → PEL에 남아서 XAUTOCLAIM으로 재처리
                }
            }
        } catch (Exception e) {
            log.error("consume 오류: {}", e.getMessage());
        }
    }

    /**
     * PEL 재처리 - 서버 죽었다 살아났을 때
     * 5분 이상 처리 안 된 메시지 XAUTOCLAIM으로 재처리
     */
    @Scheduled(fixedDelay = 60000)
    public void reclaimPending() {
        try {
            PendingMessagesSummary pending = redisTemplate.opsForStream().pending(
                    RedisStreamConfig.STREAM_ISSUANCE,
                    RedisStreamConfig.GROUP_ISSUANCE
            );

            if (pending == null || pending.getTotalPendingMessages() == 0) return;

            log.info("PEL 재처리 시작: pending={}", pending.getTotalPendingMessages());

            // 5분 이상 미처리 메시지 reclaim
            redisTemplate.opsForStream().claim(
                    RedisStreamConfig.STREAM_ISSUANCE,
                    RedisStreamConfig.GROUP_ISSUANCE,
                    RedisStreamConfig.CONSUMER_NAME,
                    Duration.ofMinutes(5),
                    RecordId.of("0-0")
            );

        } catch (Exception e) {
            log.error("PEL reclaim 오류: {}", e.getMessage());
        }
    }
}