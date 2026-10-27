package com.portfolio.ticketing.user_management.internal.exception;

import com.portfolio.ticketing.core.common.exception.DomainException;
import com.portfolio.ticketing.core.common.exception.ErrorType;

public class ForbiddenAccessException extends DomainException {
    public ForbiddenAccessException() {
        super("action is forbidden - you don't have permission to modify this resource", ErrorType.FORBIDDEN);
    }
}
