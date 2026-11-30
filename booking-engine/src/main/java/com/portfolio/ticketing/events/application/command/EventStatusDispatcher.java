package com.portfolio.ticketing.events.application.command;

import com.portfolio.ticketing.events.domain.event.EventStatus;
import com.portfolio.ticketing.events.domain.event.exception.EventStatusHandlerNotFoundException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class EventStatusDispatcher {
    private final List<EventstatusHandler> handlers;

    public EventStatusDispatcher(List<EventstatusHandler> handlers) {
        this.handlers = handlers;
    }

    public void dispatch(UUID id, EventStatus status) {
        EventstatusHandler handler = handlers.stream().filter(el -> el.supportedStatus() == status).findFirst()
                .orElseThrow(() -> new EventStatusHandlerNotFoundException(status));

        handler.handle(id);
    }
}
