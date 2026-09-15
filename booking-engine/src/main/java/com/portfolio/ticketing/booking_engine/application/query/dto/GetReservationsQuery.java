package com.portfolio.ticketing.booking_engine.application.query.dto;

import java.time.Instant;

public record GetReservationsQuery(String userId, Integer page, Integer size, Instant dateFrom, Instant dateTo) {
}
