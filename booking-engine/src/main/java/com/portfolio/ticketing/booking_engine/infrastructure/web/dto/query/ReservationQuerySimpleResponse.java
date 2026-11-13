package com.portfolio.ticketing.booking_engine.infrastructure.web.dto.query;

import com.portfolio.ticketing.booking_engine.application.query.reservation.dto.ReservationQuerySimpleResponseDto;

import java.time.Instant;
import java.util.UUID;

public record ReservationQuerySimpleResponse(UUID id, UUID eventId, String status, long seatsCount, Instant expiredAt,
                                             Instant createdAt, Instant updatedAt) {
    public static ReservationQuerySimpleResponse fromAppDto(ReservationQuerySimpleResponseDto reservation) {
        return new ReservationQuerySimpleResponse(reservation.id(), reservation.eventId(), reservation.status(), reservation.seatsCount(), reservation.expiredAt(), reservation.createdAt(), reservation.expiredAt());
    }
}
