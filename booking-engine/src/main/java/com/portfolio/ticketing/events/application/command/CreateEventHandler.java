package com.portfolio.ticketing.events.application.command;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.portfolio.ticketing.events.application.command.dto.CreateEventCommand;
import com.portfolio.ticketing.events.domain.event.Event;
import com.portfolio.ticketing.events.domain.event.EventId;
import com.portfolio.ticketing.events.domain.event.EventRepository;

@Service
public class CreateEventHandler {
    private final EventRepository repository;

    public CreateEventHandler(EventRepository repository) {
        this.repository = repository;
    }

    @Transactional(rollbackFor = Exception.class)
    public void handle(CreateEventCommand command) {
        EventId id = new EventId(UUID.randomUUID());
        Event event = Event.create(id, command.eventDate(), command.name(), command.description(),
                command.totalSeatsCount());

        repository.save(event);
    }
}
