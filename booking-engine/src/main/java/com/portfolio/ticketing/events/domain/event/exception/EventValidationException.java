package com.portfolio.ticketing.events.domain.event.exception;

import com.portfolio.ticketing.core.common.exception.DomainException;
import com.portfolio.ticketing.core.common.exception.ErrorType;

public class EventValidationException extends DomainException {
    public EventValidationException(String message) {
        super(message, ErrorType.VALIDATION_ERROR);
    }
}
