package com.portfolio.ticketing.events.application.command;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.portfolio.ticketing.events.domain.event.EventStatus;
import com.portfolio.ticketing.events.domain.event.exception.EventStatusHandlerNotFoundException;

@Component
public class EventStatusDispatcher {
    private final List<EventstatusHandler> handlers;

    public EventStatusDispatcher(List<EventstatusHandler> handlers) {
        this.handlers = handlers;
    }

    public void dispatch(UUID id, EventStatus status) {
        EventstatusHandler handler = handlers.stream().filter(el -> el.supportedStatus() == status).findFirst()
                .orElseThrow(() -> new EventStatusHandlerNotFoundException(
                        "handler for status " + status + "does not exist"));

        handler.handle(id);
    }
}
