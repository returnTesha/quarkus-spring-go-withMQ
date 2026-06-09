package com.dainleaders.core.badge.query.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class BadgeVerifyService {

    private final RestClient restClient;

    @Value("${service.core-anchor.url:http://localhost:8082}")
    private String coreAnchorUrl;

    /**
     * Go(core-anchor)로 배지 검증 HTTP 요청
     * Go → Polygon 조회 → 검증 결과 반환
     */
    public Map verify(String badgeId) {
        log.info("Go 검증 요청: badgeId={}", badgeId);

        return restClient.get()
                .uri(coreAnchorUrl + "/verify/" + badgeId)
                .retrieve()
                .body(Map.class);
    }
}