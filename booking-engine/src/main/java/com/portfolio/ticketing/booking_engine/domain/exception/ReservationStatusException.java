package com.portfolio.ticketing.booking_engine.domain.exception;

public class ReservationStatusException extends RuntimeException {
    public ReservationStatusException(String message) {
        super(message);
    }
}
