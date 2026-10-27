package com.portfolio.ticketing.booking_engine.infrastructure.web;

import com.portfolio.ticketing.booking_engine.domain.reservation.exception.InvalidReservationStatusTransitionException;
import com.portfolio.ticketing.booking_engine.domain.reservation.exception.ReservationExpiredException;
import com.portfolio.ticketing.booking_engine.domain.reservation.exception.ReservationNotFoundException;
import com.portfolio.ticketing.booking_engine.domain.reservation.exception.ReservationOwnershipException;
import com.portfolio.ticketing.booking_engine.domain.seat.exception.InvalidSeatStatusTransitionException;
import com.portfolio.ticketing.booking_engine.domain.seat.exception.SeatNotFoundException;
import com.portfolio.ticketing.booking_engine.infrastructure.web.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ReservationExceptionHandler {

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleOptimisticLockingException(ObjectOptimisticLockingFailureException ex) {
        return new ErrorResponse("SEAT_CONCURRENT_MODIFICATION",
                "The seat you are trying to reserve has been modified concurrently. Please try again.");
    }

    @ExceptionHandler({InvalidReservationStatusTransitionException.class, InvalidSeatStatusTransitionException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleDomainStatusException(RuntimeException ex) {
        return new ErrorResponse("BUSINESS_RULE_VIOLATION", ex.getMessage());
    }

    @ExceptionHandler(ReservationOwnershipException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ErrorResponse handleOwnershipException(ReservationOwnershipException ex) {
        return new ErrorResponse("FORBIDDEN_ACTION", ex.getMessage());
    }

    @ExceptionHandler({SeatNotFoundException.class, ReservationNotFoundException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleResourceNotFound(RuntimeException ex) {
        return new ErrorResponse("RESOURCE_NOT_FOUND", ex.getMessage());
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

    @ExceptionHandler(ReservationExpiredException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleExpiredException(ReservationExpiredException ex) {
        return new ErrorResponse(
                "RESERVATION_EXPIRED",
                "Your reservation has expired and the seats have returned to the general pool.");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleIllegalArgumentException(IllegalArgumentException ex) {
        return new ErrorResponse(
                "BAD_REQUEST",
                ex.getMessage());
    }
}
