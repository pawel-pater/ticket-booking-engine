package com.portfolio.ticketing.user_management.internal.exception;

import com.portfolio.ticketing.core.common.exception.DomainException;
import com.portfolio.ticketing.core.common.exception.ErrorType;

public class UserAccessException extends DomainException {
    public UserAccessException(String message) {
        super(message, ErrorType.FORBIDDEN);
    }
}
