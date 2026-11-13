package com.portfolio.ticketing.booking_engine.application.query.reservation.dto;

import java.time.Instant;
import java.util.UUID;

public record ReservationFlatDto(UUID id,
                                 UUID eventId,
                                 Instant expiredAt,
                                 String status,
                                 Instant createdAt,
                                 Instant updatedAt) {
}
