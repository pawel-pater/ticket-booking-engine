package com.portfolio.ticketing.booking_engine.application.query.seat;

import com.portfolio.ticketing.booking_engine.application.query.seat.dto.SeatQueryResponseDto;

import java.util.List;
import java.util.UUID;

public interface SeatQueryRepository {
    List<SeatQueryResponseDto> getSeatsByEventId(UUID eventId);

    List<SeatQueryResponseDto> getSeatsByReservationId(UUID reservationId);
}
