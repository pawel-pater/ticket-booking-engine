package com.portfolio.ticketing.user_management.internal.exception;

import com.portfolio.ticketing.core.common.exception.DomainException;
import com.portfolio.ticketing.core.common.exception.ErrorType;

import java.util.UUID;

public class UserNotFoundException extends DomainException {
    public UserNotFoundException(UUID id) {
        super("user with " + id + " not found", ErrorType.NOT_FOUND);
    }
}
