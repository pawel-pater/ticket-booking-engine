package com.portfolio.ticketing.booking_engine.application.command.dto;

import java.util.List;

public record CreateReservationCommand(String userId, String eventId, List<String> seatIds) {
}
