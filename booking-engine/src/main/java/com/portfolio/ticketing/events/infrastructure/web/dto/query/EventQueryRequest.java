package com.portfolio.ticketing.events.infrastructure.web.dto.query;


import com.portfolio.ticketing.events.application.query.dto.EventQueryFilterDto;

import java.time.Instant;

public record EventQueryRequest(String search, String status, Instant dateFrom, Instant dateTo) {
    public EventQueryFilterDto toAppDto() {
        return new EventQueryFilterDto(this.search, this.status, this.dateFrom, this.dateTo);
    }
}
