package com.portfolio.ticketing.user_management.internal.exception;

import com.portfolio.ticketing.core.common.exception.DomainException;
import com.portfolio.ticketing.core.common.exception.ErrorType;

public class PasswordsDoNotMatchException extends DomainException {
    public PasswordsDoNotMatchException() {
        super("newPassword and repeatPassword are not the same", ErrorType.VALIDATION_ERROR);
    }
}
