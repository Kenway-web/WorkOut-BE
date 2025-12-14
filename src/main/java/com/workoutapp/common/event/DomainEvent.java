package com.workoutapp.common.event;

import java.time.Instant;
import java.util.UUID;

public interface DomainEvent {
    UUID getEventId();
    Instant getOccurredAt();
    String getEventType();
    String getAggregateId();
    String getAggregateType();
}


