package com.portfolio.ticketing.events.infrastructure.web.dto.query;


import com.portfolio.ticketing.events.application.query.dto.EventQueryFilterDto;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;

public record EventQueryRequest(String search, String status, LocalDate dateFrom, LocalDate dateTo) {
    public EventQueryFilterDto toAppDto() {
        return toAppDto(ZoneOffset.UTC);
    }

    public EventQueryFilterDto toAppDto(ZoneId zoneId) {
        Instant fromInclusive = this.dateFrom() != null ? this.dateFrom().atStartOfDay(zoneId).toInstant() : null;
        Instant toExclusive = this.dateTo() != null ? this.dateTo.plusDays(1).atStartOfDay(zoneId).toInstant() : null;

        return new EventQueryFilterDto(this.search, this.status, fromInclusive, toExclusive);
    }
}
