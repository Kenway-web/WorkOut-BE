package com.workoutapp.common.util;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.UUID;

@Component
public class IdempotencyKeyValidator {

    private final RedisTemplate<String, String> redisTemplate;
    private static final String IDEMPOTENCY_KEY_PREFIX = "idempotency:";
    private static final Duration KEY_TTL = Duration.ofHours(24);

    public IdempotencyKeyValidator(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean isKeyProcessed(String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.isEmpty()) {
            return false;
        }
        return Boolean.TRUE.equals(redisTemplate.hasKey(IDEMPOTENCY_KEY_PREFIX + idempotencyKey));
    }

    public void markKeyAsProcessed(String idempotencyKey) {
        if (idempotencyKey != null && !idempotencyKey.isEmpty()) {
            redisTemplate.opsForValue().set(
                    IDEMPOTENCY_KEY_PREFIX + idempotencyKey,
                    "processed",
                    KEY_TTL
            );
        }
    }

    public String generateIdempotencyKey() {
        return UUID.randomUUID().toString();
    }
}


