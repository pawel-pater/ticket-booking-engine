package com.portfolio.ticketing.auth.exception;

import com.portfolio.ticketing.core.common.exception.DomainException;
import com.portfolio.ticketing.core.common.exception.ErrorType;

public class InvalidCredentialsException extends DomainException {
    public InvalidCredentialsException() {
        super("email or password is incorrect", ErrorType.UNAUTHENTICATED);
    }
}
