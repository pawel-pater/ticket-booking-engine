package com.portfolio.ticketing.booking_engine.application.command.dto;

import java.util.Set;

public record CreateReservationCommand(String userId, String eventId, Set<String> seatIds) {
}
