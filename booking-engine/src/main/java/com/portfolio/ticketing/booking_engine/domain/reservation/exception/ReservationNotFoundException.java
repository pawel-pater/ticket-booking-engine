package com.portfolio.ticketing.booking_engine.domain.reservation.exception;

import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationId;
import com.portfolio.ticketing.core.common.exception.DomainException;
import com.portfolio.ticketing.core.common.exception.ErrorType;

public class ReservationNotFoundException extends DomainException {
    public ReservationNotFoundException(ReservationId reservationId) {
        super("reservation with id " + reservationId.value() + " not found", ErrorType.NOT_FOUND);
    }
}
