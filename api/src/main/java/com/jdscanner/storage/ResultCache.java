package com.jdscanner.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jdscanner.model.MatchResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

/** Redis cache for match results. A Redis failure is logged and treated as a cache miss. */
@Component
public class ResultCache {

    private static final Logger log = LoggerFactory.getLogger(ResultCache.class);
    private static final String PREFIX = "match:";
    private static final Duration TTL = Duration.ofHours(24);

    private final StringRedisTemplate redis;
    private final ObjectMapper mapper;

    public ResultCache(StringRedisTemplate redis, ObjectMapper mapper) {
        this.redis = redis;
        this.mapper = mapper;
    }

    public Optional<MatchResult> get(String hash) {
        try {
            String json = redis.opsForValue().get(PREFIX + hash);
            return json == null ? Optional.empty() : Optional.of(mapper.readValue(json, MatchResult.class));
        } catch (Exception e) {
            log.warn("Cache read failed: {}", e.getMessage());
            return Optional.empty();
        }
    }

    public void put(MatchResult result) {
        try {
            redis.opsForValue().set(PREFIX + result.requestHash(), mapper.writeValueAsString(result), TTL);
        } catch (Exception e) {
            log.warn("Cache write failed: {}", e.getMessage());
        }
    }
}
