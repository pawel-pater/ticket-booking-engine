package com.portfolio.ticketing.booking_engine.domain.seat.exception;

import com.portfolio.ticketing.booking_engine.domain.seat.SeatStatus;
import com.portfolio.ticketing.core.common.exception.DomainException;
import com.portfolio.ticketing.core.common.exception.ErrorType;

public class InvalidSeatStatusTransitionException extends DomainException {
    public InvalidSeatStatusTransitionException(SeatStatus currentStatus, SeatStatus targetStatus) {
        super(String.format("cannot change seat status from %s to %s", currentStatus.toString(), targetStatus.toString()), ErrorType.CONFLICT);
    }
};
