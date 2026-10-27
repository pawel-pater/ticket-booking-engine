package com.portfolio.ticketing.booking_engine.domain.reservation.exception;

import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationId;

public class ReservationInconsistentSeatDataException extends RuntimeException {
    public ReservationInconsistentSeatDataException(ReservationId reservationId) {
        super("inconsistent data critical error: missing seats for reservation with id " + reservationId.value());
    }
}
