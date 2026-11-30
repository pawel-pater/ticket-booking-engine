package com.portfolio.ticketing.events.domain.event.exception;

import com.portfolio.ticketing.core.common.exception.DomainException;
import com.portfolio.ticketing.core.common.exception.ErrorType;
import com.portfolio.ticketing.events.domain.event.EventStatus;

public class InvalidEventStatusTransitionException extends DomainException {
    public InvalidEventStatusTransitionException(EventStatus currentStatus, EventStatus targetStatus) {
        super(String.format("cannot change status from %s to %s", currentStatus.toString(), targetStatus.toString()), ErrorType.CONFLICT);
    }
}
