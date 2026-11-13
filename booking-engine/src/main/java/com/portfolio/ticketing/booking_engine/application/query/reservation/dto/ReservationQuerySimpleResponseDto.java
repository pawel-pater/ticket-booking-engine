package com.portfolio.ticketing.booking_engine.application.query.reservation.dto;

import java.time.Instant;
import java.util.UUID;

public record ReservationQuerySimpleResponseDto(UUID id, UUID eventId, long seatsCount,
                                                Instant expiredAt,
                                                String status, Instant createdAt, Instant updatedAt) {
}
