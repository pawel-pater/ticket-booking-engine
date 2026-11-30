package com.portfolio.ticketing.booking_engine.domain.reservation.exception;

import com.portfolio.ticketing.core.common.exception.DomainException;
import com.portfolio.ticketing.core.common.exception.ErrorType;

public class ReservationOwnershipException extends DomainException {
    public ReservationOwnershipException() {
        super("action is forbidden - you don't have permission to modify this resource", ErrorType.FORBIDDEN);
    }
}
