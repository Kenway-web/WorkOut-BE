package com.workoutapp.common.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SimpleEventPublisher implements EventPublisher {

    @Override
    public void publish(DomainEvent event) {
        // For now, just log. Later can be extended to write to outbox table
        // or directly publish to Kafka
        log.debug("Domain event published: {} - {}", event.getEventType(), event.getAggregateId());
    }
}


