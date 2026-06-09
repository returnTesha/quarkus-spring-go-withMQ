package com.dainleaders.core.common.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.stream.StreamMessageListenerContainer;
import org.springframework.data.redis.stream.Subscription;

import java.net.InetAddress;
import java.time.Duration;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class RedisStreamConfig {

    private final RedisConnectionFactory connectionFactory;
    private final RedisTemplate<String, String> redisTemplate;

    // Stream 키
    public static final String STREAM_ISSUANCE = "stream:badge:issuance";   // Quarkus → Spring
    public static final String STREAM_ANCHOR   = "stream:badge:anchor";     // Spring  → Go

    // Consumer Group
    public static final String GROUP_ISSUANCE = "badge-issuance-group";
    public static final String CONSUMER_NAME  = "core-consumer-" + getHostname();

    private static String getHostname() {
        try{
            return InetAddress.getLocalHost().getHostName();
        }catch (Exception e){
            return "unknown";
        }
    }

    /**
     * 서버 시작 시 Consumer Group 자동 생성
     * 이미 있으면 무시
     */
    @PostConstruct
    public void initConsumerGroups() {
        createGroupIfNotExists(STREAM_ISSUANCE, GROUP_ISSUANCE);
    }

    private void createGroupIfNotExists(String streamKey, String groupName) {
        try {
            redisTemplate.opsForStream().createGroup(streamKey, ReadOffset.from("0"), groupName);
            log.info("Consumer Group 생성: {} / {}", streamKey, groupName);
        } catch (Exception e) {
            log.info("Consumer Group 이미 존재: {} / {}", streamKey, groupName);
        }
    }
}