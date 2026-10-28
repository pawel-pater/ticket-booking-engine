package com.portfolio.ticketing.booking_engine.domain.seat.exception;

import com.portfolio.ticketing.booking_engine.domain.seat.SeatId;
import com.portfolio.ticketing.core.common.exception.DomainException;
import com.portfolio.ticketing.core.common.exception.ErrorType;

public class SeatEventMismatchException extends DomainException {
    public SeatEventMismatchException(SeatId seatId) {
        super("seat with id " + seatId.value().toString() + " not belong to this event", ErrorType.CONFLICT);
    }
}
