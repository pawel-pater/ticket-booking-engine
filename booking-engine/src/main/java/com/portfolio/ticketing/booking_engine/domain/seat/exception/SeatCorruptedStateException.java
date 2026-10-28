package com.portfolio.ticketing.booking_engine.domain.seat.exception;

import com.portfolio.ticketing.booking_engine.domain.seat.SeatId;

public class SeatCorruptedStateException extends IllegalStateException {
    public SeatCorruptedStateException(SeatId seatId) {
        super(
                String.format("corrupted seat state critical error. Seat with id %s has status LOCKED but does not have reservationId assigned", seatId.value().toString())
        );
    }
}
