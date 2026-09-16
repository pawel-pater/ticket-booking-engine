package com.portfolio.ticketing.booking_engine.application.command.dto;

import java.util.Set;
import java.util.UUID;

public record CreateReservationCommand(UUID userId, UUID eventId, Set<UUID> seatIds) {
}
