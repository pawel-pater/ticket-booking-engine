package com.portfolio.ticketing.events.infrastructure.web.dto.query;


import com.portfolio.ticketing.core.common.utils.TextNormalizer;
import com.portfolio.ticketing.events.application.query.dto.EventQueryFilterDto;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

public record EventQueryRequest(String search, String status, LocalDate dateFrom, LocalDate dateTo) {
    private static final ZoneId DEFAULT_ZONE = ZoneId.of("Europe/Warsaw");

    public EventQueryFilterDto toAppDto() {
        return toAppDto(DEFAULT_ZONE);
    }

    public EventQueryFilterDto toAppDto(ZoneId zoneId) {
        Instant fromInclusive = this.dateFrom() != null ? this.dateFrom().atStartOfDay(zoneId).toInstant() : null;
        Instant toExclusive = this.dateTo() != null ? this.dateTo.plusDays(1).atStartOfDay(zoneId).toInstant() : null;

        return new EventQueryFilterDto(TextNormalizer.trimOrNull(this.search), this.status, fromInclusive, toExclusive);
    }
}
