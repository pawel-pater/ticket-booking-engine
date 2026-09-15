package com.portfolio.ticketing.booking_engine.application.query.dto;

import java.time.Instant;
import java.util.List;

import com.portfolio.ticketing.booking_engine.domain.ReservationStatus;

public record ReservationDetailsResponse(String reservationId, String eventId, List<EventSeatDetailsResponse> seats,
                ReservationStatus status,
                Instant createdAt, Instant updatedAt, Instant expiredAt) {
}
