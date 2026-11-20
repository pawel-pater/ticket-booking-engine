package com.portfolio.ticketing.events.application.command;

import com.portfolio.ticketing.core.common.EventCreatedDomainEvent;
import com.portfolio.ticketing.events.application.command.dto.CreateEventCommand;
import com.portfolio.ticketing.events.domain.event.Event;
import com.portfolio.ticketing.events.domain.event.EventId;
import com.portfolio.ticketing.events.domain.event.EventRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CreateEventHandler {
    private final EventRepository repository;
    private final ApplicationEventPublisher eventPublisher;

    public CreateEventHandler(EventRepository repository, ApplicationEventPublisher eventPublisher) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public UUID handle(CreateEventCommand command) {
        EventId id = new EventId(UUID.randomUUID());
        Event event = Event.create(id, command.eventDate(), command.name(), command.description(), command.location(),
                command.totalSeatsCount());

        repository.save(event);

        eventPublisher
                .publishEvent(new EventCreatedDomainEvent(event.getId().value(), event.getTotalSeatsCount()));

        return event.getId().value();
    }
}
