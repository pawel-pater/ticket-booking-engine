package com.portfolio.ticketing.booking_engine.application.query.reservation.dto;

import com.portfolio.ticketing.booking_engine.application.query.seat.dto.SeatQueryResponseDto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ReservationQueryResponseDto(UUID id, UUID eventId, List<SeatQueryResponseDto> seats,
                                          Instant expiredAt,
                                          String status, Instant createdAt, Instant updatedAt) {
    public static ReservationQueryResponseDto combine(ReservationFlatDto reservation, List<SeatQueryResponseDto> seats) {
        return new ReservationQueryResponseDto(reservation.id(), reservation.eventId(), seats, reservation.expiredAt(), reservation.status(), reservation.createdAt(), reservation.updatedAt());
    }
}
