package com.portfolio.ticketing.booking_engine.application.query.reservation.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ReservationQueryFilterDto(String status, Instant eventDateFrom, Instant eventDateTo,
                                        List<UUID> eventIds) {
    public ReservationQueryFilterDto withEventIds(List<UUID> newEventIds) {
        return new ReservationQueryFilterDto(
                this.status,
                this.eventDateFrom,
                this.eventDateTo,
                newEventIds == null ? List.of() : List.copyOf(newEventIds)
        );
    }
}
