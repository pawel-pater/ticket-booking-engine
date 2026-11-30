package com.portfolio.ticketing.events.application.command;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.ticketing.core.common.EventCreatedDomainEvent;
import com.portfolio.ticketing.core.outbox.infrastructure.application.OutboxPort;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class EventCreatedOutboxDispatcher {
    private final OutboxPort outboxPort;
    private final ObjectMapper objectMapper;


    public EventCreatedOutboxDispatcher(OutboxPort outboxPort, ObjectMapper objectMapper) {
        this.outboxPort = outboxPort;
        this.objectMapper = objectMapper;
    }

    @EventListener
    public void dispatchToOutbox(EventCreatedDomainEvent event) throws JsonProcessingException {
        String payload = objectMapper.writeValueAsString(event);
        outboxPort.saveMessage(event.getClass().getSimpleName(),payload);
    }
}
