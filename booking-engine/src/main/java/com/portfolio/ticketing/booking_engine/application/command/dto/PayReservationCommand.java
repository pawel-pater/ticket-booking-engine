package com.portfolio.ticketing.booking_engine.application.command.dto;

import java.time.Instant;

public record PayReservationCommand(String reservationId, String requestingUserId, Instant paymentTime) {
}
