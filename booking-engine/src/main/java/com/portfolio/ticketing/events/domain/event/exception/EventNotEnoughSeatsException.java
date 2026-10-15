package com.portfolio.ticketing.events.domain.event.exception;

public class EventNotEnoughSeatsException extends RuntimeException {
    public EventNotEnoughSeatsException(String message) {
        super(message);
    }
}
