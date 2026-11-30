package com.portfolio.ticketing.events.domain.event.exception;

import com.portfolio.ticketing.events.domain.event.EventStatus;

public class EventStatusHandlerNotFoundException extends RuntimeException {
    public EventStatusHandlerNotFoundException(EventStatus status) {
        super(String.format("system has not handler for this status: %s", status.toString()));
    }
}
