package com.portfolio.ticketing.events.application.command;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.portfolio.ticketing.events.domain.event.Event;
import com.portfolio.ticketing.events.domain.event.EventId;
import com.portfolio.ticketing.events.domain.event.EventRepository;
import com.portfolio.ticketing.events.domain.event.EventStatus;
import com.portfolio.ticketing.events.domain.event.exception.EventNotFoundException;

@Service
public class CancelEventHandler implements EventstatusHandler {
    private final EventRepository repository;

    public CancelEventHandler(EventRepository repository) {
        this.repository = repository;
    }

    @Override
    public EventStatus supportedStatus() {
        return EventStatus.CANCELLED;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(UUID id) {
        EventId eventId = new EventId(id);

        Event event = this.repository.findById(eventId).orElseThrow(
                () -> new EventNotFoundException("event with id: " + id.toString() + " not found"));

        event.cancel();

        repository.save(event);
    }
}