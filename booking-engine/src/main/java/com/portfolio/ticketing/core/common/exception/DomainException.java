package com.portfolio.ticketing.core.common.exception;


public abstract class DomainException extends RuntimeException {
    private final ErrorType errorType;

    public DomainException(String message, ErrorType errorType) {
        super(message);
        this.errorType = errorType;
    }

    public ErrorType getErrorType() {
        return errorType;
    }
}
