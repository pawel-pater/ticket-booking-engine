package com.portfolio.ticketing.events.application.query.dto;

import java.time.Instant;

public record EventQueryFilterDto(String search, String status, Instant dateFrom, Instant dateTo) {
}
