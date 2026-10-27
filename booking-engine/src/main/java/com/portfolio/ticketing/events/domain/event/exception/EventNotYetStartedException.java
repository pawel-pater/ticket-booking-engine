package com.portfolio.ticketing.events.domain.event.exception;

import com.portfolio.ticketing.core.common.exception.DomainException;
import com.portfolio.ticketing.core.common.exception.ErrorType;
import com.portfolio.ticketing.events.domain.event.EventId;

public class EventNotYetStartedException extends DomainException {
    public EventNotYetStartedException(EventId id) {
        super("event with id " + id.value() + " cannot be completed before it starts", ErrorType.CONFLICT);
    }
}
