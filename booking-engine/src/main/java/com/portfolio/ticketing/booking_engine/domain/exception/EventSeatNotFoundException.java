package com.portfolio.ticketing.booking_engine.domain.exception;

public class EventSeatNotFoundException extends RuntimeException {
    public EventSeatNotFoundException(String message) {
        super(message);
    }
}
