package com.portfolio.ticketing.booking_engine.domain.seat.exception;

import com.portfolio.ticketing.booking_engine.domain.seat.SeatId;
import com.portfolio.ticketing.core.common.exception.DomainException;
import com.portfolio.ticketing.core.common.exception.ErrorType;

public class SeatLockedByAnotherReservationException extends DomainException {
    public SeatLockedByAnotherReservationException(SeatId seatId) {
        super("seat " + seatId.value().toString() + " is blocked by other reservation", ErrorType.CONFLICT);
    }
}
