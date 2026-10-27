package com.portfolio.ticketing.events.domain.event.exception;

import com.portfolio.ticketing.core.common.exception.DomainException;
import com.portfolio.ticketing.core.common.exception.ErrorType;
import com.portfolio.ticketing.events.domain.event.EventId;

public class EventNotFoundException extends DomainException {
    public EventNotFoundException(EventId eventId) {
        super("event with id: " + eventId.value() + " not found", ErrorType.NOT_FOUND);
    }
}
