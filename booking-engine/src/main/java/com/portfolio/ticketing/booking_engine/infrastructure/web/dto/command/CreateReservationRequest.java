package com.portfolio.ticketing.booking_engine.infrastructure.web.dto.command;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Set;
import java.util.UUID;

public record CreateReservationRequest(
        @NotNull(message = "Event ID must not be blank") UUID eventId,

        @NotEmpty(message = "Seat IDs must not be empty") Set<@NotNull UUID> seatIds) {
}
