package com.portfolio.ticketing.user_management.internal.exception;

import com.portfolio.ticketing.core.common.exception.DomainException;
import com.portfolio.ticketing.core.common.exception.ErrorType;

public class OldPasswordIsIncorrectException extends DomainException {
    public OldPasswordIsIncorrectException(String message) {
        super(message, ErrorType.VALIDATION_ERROR);
    }
}
