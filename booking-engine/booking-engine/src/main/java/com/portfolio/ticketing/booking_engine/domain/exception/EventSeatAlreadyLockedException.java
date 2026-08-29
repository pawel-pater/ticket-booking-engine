package com.portfolio.ticketing.booking_engine.domain.exception;

public class EventSeatAlreadyLockedException extends RuntimeException {
    public EventSeatAlreadyLockedException(String message) {
        super(message);
    }
};
