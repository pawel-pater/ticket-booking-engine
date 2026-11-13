package com.portfolio.ticketing.booking_engine.infrastructure.web.dto.query;

import com.portfolio.ticketing.booking_engine.application.query.seat.dto.SeatQueryResponseDto;

import java.util.UUID;

public record SeatQueryResponse(UUID id, String seatNumber, String status) {
    public static SeatQueryResponse fromAppDto(SeatQueryResponseDto seat) {
        return new SeatQueryResponse(seat.id(), seat.seatNumber(), seat.status());
    }
}
