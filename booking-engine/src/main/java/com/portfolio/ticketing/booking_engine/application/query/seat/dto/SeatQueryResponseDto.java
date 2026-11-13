package com.portfolio.ticketing.booking_engine.application.query.seat.dto;

import java.util.UUID;

public record SeatQueryResponseDto(UUID id, String seatNumber, String status) {
}
