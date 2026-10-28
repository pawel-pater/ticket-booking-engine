package com.portfolio.ticketing.auth.exception;

import com.portfolio.ticketing.core.common.exception.DomainException;
import com.portfolio.ticketing.core.common.exception.ErrorType;

public class InvalidTokenException extends DomainException {
    public InvalidTokenException() {
        super("Invalid or expired refresh token", ErrorType.UNAUTHENTICATED);
    }
}
