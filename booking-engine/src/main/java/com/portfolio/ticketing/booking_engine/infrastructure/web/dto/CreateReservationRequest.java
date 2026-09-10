package com.portfolio.ticketing.booking_engine.infrastructure.web.dto;

import java.util.Set;
import java.util.UUID;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record CreateReservationRequest(
                @NotNull(message = "Event ID must not be blank") UUID eventId,

                @NotEmpty(message = "Seat IDs must not be empty") Set<@NotNull UUID> seatIds) {
}
