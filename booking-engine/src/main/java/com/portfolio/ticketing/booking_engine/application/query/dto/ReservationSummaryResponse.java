package com.portfolio.ticketing.booking_engine.application.query.dto;

import java.time.Instant;

import com.portfolio.ticketing.booking_engine.domain.ReservationStatus;

public record ReservationSummaryResponse(String reservationId, String eventId, ReservationStatus reservationStatus,
        int seatsCount, Instant createdAt, Instant updatedAt, Instant expiredAt) {
}
