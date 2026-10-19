package com.portfolio.ticketing.events.application.command;

import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.portfolio.ticketing.core.common.EventCreatedIntegrationEvent;
import com.portfolio.ticketing.events.application.command.dto.CreateEventCommand;
import com.portfolio.ticketing.events.domain.event.Event;
import com.portfolio.ticketing.events.domain.event.EventId;
import com.portfolio.ticketing.events.domain.event.EventRepository;

@Service
public class CreateEventHandler {
    private final EventRepository repository;
    private final ApplicationEventPublisher eventPublisher;

    public CreateEventHandler(EventRepository repository, ApplicationEventPublisher eventPublisher) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(rollbackFor = Exception.class)
    public UUID handle(CreateEventCommand command) {
        EventId id = new EventId(UUID.randomUUID());
        Event event = Event.create(id, command.eventDate(), command.name(), command.description(),
                command.totalSeatsCount());

        repository.save(event);

        eventPublisher
                .publishEvent(new EventCreatedIntegrationEvent(event.getId().value(), event.getTotalSeatsCount()));

        return event.getId().value();
    }
}
