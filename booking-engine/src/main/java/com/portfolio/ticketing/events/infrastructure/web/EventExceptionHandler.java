package com.portfolio.ticketing.events.infrastructure.web;

import com.portfolio.ticketing.booking_engine.infrastructure.web.dto.ErrorResponse;
import com.portfolio.ticketing.events.domain.event.exception.EventNotFoundException;
import com.portfolio.ticketing.events.domain.event.exception.EventStatusHandlerNotFoundException;
import com.portfolio.ticketing.events.domain.event.exception.InvalidEventStatusTransitionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class EventExceptionHandler {

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleOptimisticLockingException(ObjectOptimisticLockingFailureException ex) {
        return new ErrorResponse("EVENT_CONCURRENT_MODIFICATION",
                "The event you are trying to modify has been modified concurrently. Please try again.");
    }

    @ExceptionHandler({EventNotFoundException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleResourceNotFound(EventNotFoundException ex) {
        return new ErrorResponse("RESOURCE_NOT_FOUND", ex.getMessage());
    }

    @ExceptionHandler({EventStatusHandlerNotFoundException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleEventStatusHandlerNotFound(EventStatusHandlerNotFoundException ex) {
        return new ErrorResponse("UNSUPPORTED_STATUS_TRANSITION", ex.getMessage());
    }

    @ExceptionHandler({InvalidEventStatusTransitionException.class})
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleEventStatusException(InvalidEventStatusTransitionException ex) {
        return new ErrorResponse("EVENT_STATE_RULE_VIOLATION", ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleValidationExceptions(MethodArgumentNotValidException ex) {
        String errorMessage = ex.getBindingResult().getAllErrors().get(0).getDefaultMessage();
        return new ErrorResponse("VALIDATION_ERROR", errorMessage);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleMessageNotReadableException(HttpMessageNotReadableException ex) {
        return new ErrorResponse("MALFORMED_JSON_OR_UUID", ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleIllegalArgumentException(IllegalArgumentException ex) {
        return new ErrorResponse(
                "BAD_REQUEST",
                ex.getMessage());
    }
}
