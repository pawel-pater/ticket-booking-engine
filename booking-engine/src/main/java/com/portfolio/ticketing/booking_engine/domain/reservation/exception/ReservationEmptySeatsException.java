package com.portfolio.ticketing.booking_engine.domain.reservation.exception;

public class ReservationEmptySeatsException extends RuntimeException {
    public ReservationEmptySeatsException(String message) {
        super(message);
    }
}
