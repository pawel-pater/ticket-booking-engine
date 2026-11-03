package com.portfolio.ticketing.events.infrastructure.web.dto.query;


import com.portfolio.ticketing.events.application.query.dto.EventQueryFilterDto;

import java.time.Instant;

public record EventQueryRequest(String name, String status, Instant dateFrom, Instant dateTo) {
    public EventQueryFilterDto toAppDto() {
        return new EventQueryFilterDto(this.name, this.status, this.dateFrom, this.dateTo);
    }
}
