package com.portfolio.ticketing.booking_engine.domain.seat.exception;

public class SeatNotFoundException extends RuntimeException {
    public SeatNotFoundException(String message) {
        super(message);
    }
}
