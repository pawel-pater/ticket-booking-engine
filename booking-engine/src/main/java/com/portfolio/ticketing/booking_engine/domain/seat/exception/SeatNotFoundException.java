package com.portfolio.ticketing.booking_engine.domain.seat.exception;

import com.portfolio.ticketing.booking_engine.domain.seat.SeatId;
import com.portfolio.ticketing.core.common.exception.DomainException;
import com.portfolio.ticketing.core.common.exception.ErrorType;

import java.util.Set;

public class SeatNotFoundException extends DomainException {
    public SeatNotFoundException(SeatId seatId) {
        super("seat with id " + seatId.value().toString() + " not found", ErrorType.NOT_FOUND);
    }

    public SeatNotFoundException(Set<SeatId> seatIds) {
        super("some of requested seatIds not found: " + seatIds.toString(), ErrorType.NOT_FOUND);
    }
}
