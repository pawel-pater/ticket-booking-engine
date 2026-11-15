package com.portfolio.ticketing.events.infrastructure.web;

import com.portfolio.ticketing.events.application.command.CreateEventHandler;
import com.portfolio.ticketing.events.application.command.EventStatusDispatcher;
import com.portfolio.ticketing.events.application.command.dto.CreateEventCommand;
import com.portfolio.ticketing.events.infrastructure.web.dto.command.CreateEventRequest;
import com.portfolio.ticketing.events.infrastructure.web.dto.command.UpdateEventStatusRequest;
import jakarta.validation.Valid;
import org.springframework.context.annotation.Role;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/events")
public class EventCommandController {
    private final EventStatusDispatcher dispatcher;
    private final CreateEventHandler createEventHandler;

    public EventCommandController(EventStatusDispatcher dispatcher, CreateEventHandler createEventHandler) {
        this.dispatcher = dispatcher;
        this.createEventHandler = createEventHandler;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
    public UUID createEvent(@RequestBody @Valid CreateEventRequest request) {
        CreateEventCommand command = new CreateEventCommand(request.name(), request.description(), request.eventDate(),
                request.totalSeatsCount());
        return createEventHandler.handle(command);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EDITOR')")
    @ResponseStatus(HttpStatus.OK)
    public void updateEventStatus(@PathVariable UUID id, @RequestBody @Valid UpdateEventStatusRequest request) {
        dispatcher.dispatch(id, request.status());
    }
}
