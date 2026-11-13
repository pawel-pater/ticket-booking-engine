package com.portfolio.ticketing.booking_engine.infrastructure.web.dto.query;

import com.portfolio.ticketing.booking_engine.application.query.reservation.dto.ReservationQueryFilterDto;

import java.time.Instant;
import java.util.List;

public record ReservationQueryRequest(String status, Instant eventDateFrom, Instant eventDateTo) {
    public ReservationQueryFilterDto toAppDto() {
        return new ReservationQueryFilterDto(this.status, this.eventDateFrom, this.eventDateTo, List.of());
    }
}
