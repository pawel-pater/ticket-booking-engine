package com.portfolio.ticketing.events.infrastructure.web;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.portfolio.ticketing.events.application.command.CreateEventHandler;
import com.portfolio.ticketing.events.application.command.EventStatusDispatcher;
import com.portfolio.ticketing.events.application.command.UpdateEventHandler;
import com.portfolio.ticketing.events.application.command.dto.CreateEventCommand;
import com.portfolio.ticketing.events.application.command.dto.UpdateEventCommand;
import com.portfolio.ticketing.events.infrastructure.web.dto.command.CreateEventRequest;
import com.portfolio.ticketing.events.infrastructure.web.dto.command.UpdateEventRequest;
import com.portfolio.ticketing.events.infrastructure.web.dto.command.UpdateEventStatusRequest;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/events")
public class EventCommandController {
    private final EventStatusDispatcher dispatcher;
    private final CreateEventHandler createEventHandler;
    private final UpdateEventHandler updateEventHandler;

    public EventCommandController(EventStatusDispatcher dispatcher, CreateEventHandler createEventHandler,
            UpdateEventHandler updateEventHandler) {
        this.dispatcher = dispatcher;
        this.createEventHandler = createEventHandler;
        this.updateEventHandler = updateEventHandler;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
    public UUID createEvent(@RequestBody @Valid CreateEventRequest request) {
        CreateEventCommand command = new CreateEventCommand(request.name(), request.description(), request.eventDate(),
                request.totalSeatsCount());
        return createEventHandler.handle(command);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
    @ResponseStatus(HttpStatus.OK)
    public void updateEventStatus(@PathVariable UUID id, @RequestBody @Valid UpdateEventStatusRequest request) {
        dispatcher.dispatch(id, request.status());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
    @ResponseStatus(HttpStatus.OK)
    public void updateEvent(@PathVariable UUID id, @RequestBody @Valid UpdateEventRequest request) {
        UpdateEventCommand command = new UpdateEventCommand(id, request.name(), request.description(),
                request.eventDate(), request.version());
        updateEventHandler.handle(command);
    }
}
