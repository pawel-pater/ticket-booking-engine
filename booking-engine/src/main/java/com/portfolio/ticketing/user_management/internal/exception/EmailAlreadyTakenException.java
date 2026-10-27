package com.portfolio.ticketing.user_management.internal.exception;

public class EmailAlreadyTakenException extends RuntimeException {
    public EmailAlreadyTakenException(String email) {
        super("email " + email + " is already in use.");
    }
}
