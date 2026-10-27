package com.portfolio.ticketing.user_management.internal.exception;

import com.portfolio.ticketing.core.common.exception.DomainException;
import com.portfolio.ticketing.core.common.exception.ErrorType;

public class UserNotFoundException extends DomainException {
    public UserNotFoundException(String message) {
        super(message, ErrorType.NOT_FOUND);
    }
}
