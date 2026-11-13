package com.portfolio.ticketing.events.application.query.dto;

import com.portfolio.ticketing.events.domain.event.EventStatus;

import java.time.Instant;
import java.util.UUID;

public record EventQueryResponseDto(UUID id, String name, String description, EventStatus status,
                                    Instant eventDate, long totalSeatsCount, Instant createdAt, Instant updatedAt,
                                    long version) {
}
