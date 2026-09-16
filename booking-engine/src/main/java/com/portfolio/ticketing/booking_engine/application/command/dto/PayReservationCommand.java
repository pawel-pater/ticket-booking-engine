package com.portfolio.ticketing.booking_engine.application.command.dto;

import java.time.Instant;
import java.util.UUID;

public record PayReservationCommand(UUID reservationId, UUID requestingUserId, Instant paymentTime) {
}
