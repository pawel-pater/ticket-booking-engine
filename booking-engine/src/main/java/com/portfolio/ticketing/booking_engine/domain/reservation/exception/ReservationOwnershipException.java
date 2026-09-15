package com.portfolio.ticketing.booking_engine.domain.reservation.exception;

public class ReservationOwnershipException extends RuntimeException {
    public ReservationOwnershipException(String message) {
        super(message);
    }
}
