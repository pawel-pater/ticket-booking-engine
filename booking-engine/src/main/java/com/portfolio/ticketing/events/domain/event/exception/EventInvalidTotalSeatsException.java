package com.portfolio.ticketing.events.domain.event.exception;

public class EventInvalidTotalSeatsException extends RuntimeException {
    public EventInvalidTotalSeatsException(String message) {
        super(message);
    }
}
