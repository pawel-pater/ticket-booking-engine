package com.portfolio.ticketing.events.domain.event.exception;

import com.portfolio.ticketing.core.common.exception.DomainException;
import com.portfolio.ticketing.core.common.exception.ErrorType;

public class EventNotPublishedException extends DomainException {
    public EventNotPublishedException() {
        super("only published events can accept reservations", ErrorType.CONFLICT);
    }
}
