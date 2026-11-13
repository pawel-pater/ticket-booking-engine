package com.portfolio.ticketing.booking_engine.infrastructure.web.dto.query;

import com.portfolio.ticketing.booking_engine.application.query.reservation.dto.ReservationQueryResponseDto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ReservationQueryResponse(UUID id, UUID eventId, List<SeatQueryResponse> seats, String status,
                                       Instant expiredAt, Instant createdAt, Instant updatedAt) {
    public static ReservationQueryResponse fromAppDto(ReservationQueryResponseDto reservation) {
        return new ReservationQueryResponse(reservation.id(), reservation.eventId(), reservation.seats().stream().map(element -> SeatQueryResponse.fromAppDto(element)).toList(), reservation.status(), reservation.expiredAt(), reservation.createdAt(), reservation.updatedAt());
    }
}
