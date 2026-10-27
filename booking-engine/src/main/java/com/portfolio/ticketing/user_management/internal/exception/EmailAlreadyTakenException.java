package com.portfolio.ticketing.user_management.internal.exception;

import com.portfolio.ticketing.core.common.exception.DomainException;
import com.portfolio.ticketing.core.common.exception.ErrorType;

public class EmailAlreadyTakenException extends DomainException {
    public EmailAlreadyTakenException(String email) {
        super("email " + email + " is already in use.", ErrorType.CONFLICT);
    }
}
