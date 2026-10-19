package com.portfolio.ticketing.user_management.exception;

public class EmailAlreadyTakenException extends RuntimeException {
    public EmailAlreadyTakenException(String email) {
        super("Email " + email + " is already in use.");
    }
}
