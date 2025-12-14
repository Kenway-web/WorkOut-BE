package com.workoutapp.common.util;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class RateLimiter {

    private final RedisTemplate<String, String> redisTemplate;

    @Value("${workoutapp.rate-limit.requests-per-minute:60}")
    private int requestsPerMinute;

    public boolean isAllowed(String key) {
        String redisKey = "rate_limit:" + key;
        String count = redisTemplate.opsForValue().get(redisKey);

        if (count == null) {
            redisTemplate.opsForValue().set(redisKey, "1", Duration.ofMinutes(1));
            return true;
        }

        int currentCount = Integer.parseInt(count);
        if (currentCount >= requestsPerMinute) {
            return false;
        }

        redisTemplate.opsForValue().increment(redisKey);
        return true;
    }

    public boolean isAllowedForUser(UUID userId) {
        return isAllowed("user:" + userId);
    }

    public boolean isAllowedForIp(String ipAddress) {
        return isAllowed("ip:" + ipAddress);
    }
}


