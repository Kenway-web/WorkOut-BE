package com.workoutapp.config;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;

@Configuration
public class HealthConfig {

    @Bean
    public HealthIndicator redisHealthIndicator(RedisConnectionFactory connectionFactory) {
        return new HealthIndicator() {
            @Override
            public Health health() {
                try {
                    connectionFactory.getConnection().ping();
                    return Health.up().withDetail("redis", "Available").build();
                } catch (Exception e) {
                    return Health.down().withDetail("redis", "Unavailable").withException(e).build();
                }
            }
        };
    }
}


