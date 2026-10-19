package com.portfolio.ticketing.events.domain.event.exception;

public class EventStatusHandlerNotFoundException extends RuntimeException {
    public EventStatusHandlerNotFoundException(String message) {
        super(message);
    }
}
