package com.portfolio.ticketing.events.domain.event.exception;

import com.portfolio.ticketing.core.common.exception.DomainException;
import com.portfolio.ticketing.core.common.exception.ErrorType;
import com.portfolio.ticketing.events.domain.event.EventId;
import com.portfolio.ticketing.events.domain.event.EventStatus;

public class EventNotEditableException extends DomainException {
    public EventNotEditableException(String message) {
        super(message, ErrorType.UNPROCESSABLE_ENTITY);
    }

    public static EventNotEditableException cannotEditInStatus(EventId eventId, EventStatus currentStatus) {
        return new EventNotEditableException(
                "Event %s cannot be edited when status is %s".formatted(eventId.value(), currentStatus.toString())
        );
    }
}
