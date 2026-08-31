package com.portfolio.ticketing.booking_engine.domain.exception;

public class ReservationNotFound extends RuntimeException {
    public ReservationNotFound(String message) {
        super(message);
    }
}
