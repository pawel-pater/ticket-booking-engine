package com.portfolio.ticketing.booking_engine.domain.reservation.exception;

public class ReservationEmptyEventSeatsException extends RuntimeException {
    public ReservationEmptyEventSeatsException(String message) {
        super(message);
    }
}
