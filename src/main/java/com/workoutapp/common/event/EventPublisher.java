package com.workoutapp.common.event;

public interface EventPublisher {
    void publish(DomainEvent event);
}


