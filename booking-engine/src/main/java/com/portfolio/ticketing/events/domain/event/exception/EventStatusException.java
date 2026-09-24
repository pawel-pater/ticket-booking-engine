package com.portfolio.ticketing.events.domain.event.exception;

public class EventStatusException extends RuntimeException {
    public EventStatusException(String message) {
        super(message);
    }
}
