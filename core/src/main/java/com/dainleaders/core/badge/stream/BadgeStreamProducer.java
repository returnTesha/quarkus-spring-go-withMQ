package com.dainleaders.core.badge.stream;

import com.dainleaders.core.common.config.RedisStreamConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.stream.ObjectRecord;
import org.springframework.data.redis.connection.stream.StreamRecords;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class BadgeStreamProducer {

    private final RedisTemplate<String, String> redisTemplate;

    /**
     * Go(core-anchor)로 발급 앵커링 요청 produce
     * Go가 XREADGROUP으로 consume → Vault + 서명 + Polygon 앵커링
     */
    public void produceAnchorRequest(Map<String, String> message) {
        ObjectRecord<String, Map> record = StreamRecords.newRecord()
                .in(RedisStreamConfig.STREAM_ANCHOR)
                .ofObject(message);

        redisTemplate.opsForStream().add(record);
        log.info("Anchor 요청 produce: ticketId={}", message.get("ticketId"));
    }
}