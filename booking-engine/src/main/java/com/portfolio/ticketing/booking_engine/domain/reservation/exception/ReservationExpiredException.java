package com.portfolio.ticketing.booking_engine.domain.reservation.exception;

import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationId;
import com.portfolio.ticketing.core.common.exception.DomainException;
import com.portfolio.ticketing.core.common.exception.ErrorType;

public class ReservationExpiredException extends DomainException {
    public ReservationExpiredException(ReservationId reservationId) {
        super("reservation with id " + reservationId.value() + " expired", ErrorType.CONFLICT);
    }
}
