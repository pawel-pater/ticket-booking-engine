package com.portfolio.ticketing.events.domain.event.exception;

import com.portfolio.ticketing.core.common.exception.DomainException;
import com.portfolio.ticketing.core.common.exception.ErrorType;
import com.portfolio.ticketing.events.domain.event.EventId;

public class EventVersionConflictException extends DomainException {
    public EventVersionConflictException(EventId id, Long expectedVersion, Long currentVersion) {
        super(String.format(
                "version conflict for event %s: expected version %s, but current version is %s. Please refresh and try again.",
                id.value(),
                expectedVersion,
                currentVersion), ErrorType.CONFLICT);
    }
}
