package com.portfolio.ticketing.auth.exception;

import com.portfolio.ticketing.core.common.exception.DomainException;
import com.portfolio.ticketing.core.common.exception.ErrorType;

public class UserAccountDeactivatedException extends DomainException {
    public UserAccountDeactivatedException() {
        super("user account is deactivated", ErrorType.FORBIDDEN);
    }
}
