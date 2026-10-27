package com.portfolio.ticketing.booking_engine.domain.reservation.exception;

import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationStatus;
import com.portfolio.ticketing.core.common.exception.DomainException;
import com.portfolio.ticketing.core.common.exception.ErrorType;

public class InvalidReservationStatusTransitionException extends DomainException {
    public InvalidReservationStatusTransitionException(ReservationStatus currentStatus, ReservationStatus targetStatus) {
        super(String.format("cannot change reservation status from %s to %s", currentStatus.toString(), targetStatus.toString()), ErrorType.CONFLICT);
    }
}
