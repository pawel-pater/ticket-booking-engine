package com.portfolio.ticketing.events.application.command;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.portfolio.ticketing.events.domain.event.Event;
import com.portfolio.ticketing.events.domain.event.EventId;
import com.portfolio.ticketing.events.domain.event.EventRepository;
import com.portfolio.ticketing.events.domain.event.EventStatus;
import com.portfolio.ticketing.events.domain.event.exception.EventNotFoundException;

@Service
public class CompleteEventHandler implements EventstatusHandler {
    private EventRepository repository;
    private final Clock clock;

    public CompleteEventHandler(EventRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public EventStatus supportedStatus() {
        return EventStatus.COMPLETED;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(UUID id) {
        EventId eventId = new EventId(id);
        Instant now = Instant.now(clock);

        Event event = this.repository.findById(eventId).orElseThrow(
                () -> new EventNotFoundException("event with id: " + id.toString() + " not found"));

        event.complete(now);

        repository.save(event);
    }
}
