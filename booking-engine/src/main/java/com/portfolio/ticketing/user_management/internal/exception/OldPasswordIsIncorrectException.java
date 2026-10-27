package com.portfolio.ticketing.user_management.internal.exception;

public class OldPasswordIsIncorrectException extends RuntimeException {
    public OldPasswordIsIncorrectException(String message) {
        super(message);
    }
}
