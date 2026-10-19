package com.portfolio.ticketing.events.infrastructure.web;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.portfolio.ticketing.events.application.command.CreateEventHandler;
import com.portfolio.ticketing.events.application.command.EventStatusDispatcher;
import com.portfolio.ticketing.events.application.command.dto.CreateEventCommand;
import com.portfolio.ticketing.events.infrastructure.web.dto.CreateEventRequest;
import com.portfolio.ticketing.events.infrastructure.web.dto.UpdateEventStatusRequest;

import jakarta.validation.Valid;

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
    public UUID createEvent(@RequestBody @Valid CreateEventRequest request) {
        CreateEventCommand command = new CreateEventCommand(request.name(), request.description(), request.eventDate(),
                request.totalSeatsCount());
        return createEventHandler.handle(command);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void updateEventStatus(@PathVariable UUID id, @RequestBody @Valid UpdateEventStatusRequest request) {
        dispatcher.dispatch(id, request.status());
    }
}
