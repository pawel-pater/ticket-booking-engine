package com.portfolio.ticketing.booking_engine.domain.reservation.exception;

public class ReservationExpiredException extends RuntimeException {
    public ReservationExpiredException(String message) {
        super(message);
    }
}
