package com.dainleaders.stream;

import io.quarkus.redis.datasource.RedisDataSource;
import io.quarkus.redis.datasource.stream.XAddArgs;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.RequiredArgsConstructor;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.Map;

@ApplicationScoped
@RequiredArgsConstructor
public class RedisStreamProducer {

    @Inject
    RedisDataSource redis;

    @ConfigProperty(name = "stream.issuance.key", defaultValue = "stream:badge:issuance")
    String issuanceStreamKey;

    public String produce(Map<String, String> message) {
        var id = redis.stream(String.class).xadd(
                issuanceStreamKey,
                new XAddArgs(),
                message
        );
        return id.toString();
    }
}