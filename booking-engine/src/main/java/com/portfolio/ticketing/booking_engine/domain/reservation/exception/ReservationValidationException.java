package com.portfolio.ticketing.booking_engine.domain.reservation.exception;

import com.portfolio.ticketing.core.common.exception.DomainException;
import com.portfolio.ticketing.core.common.exception.ErrorType;

public class ReservationValidationException extends DomainException {
    public ReservationValidationException(String message) {
        super(message, ErrorType.VALIDATION_ERROR);
    }
}
