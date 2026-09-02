package com.portfolio.ticketing.booking_engine.domain.exception;

public class EmptyReservationEventSeatsException extends RuntimeException {
    public EmptyReservationEventSeatsException(String message) {
        super(message);
    }
}
