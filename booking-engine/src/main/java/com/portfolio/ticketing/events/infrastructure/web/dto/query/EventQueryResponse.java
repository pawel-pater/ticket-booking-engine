package com.portfolio.ticketing.events.infrastructure.web.dto.query;

import com.portfolio.ticketing.events.application.query.dto.EventQueryResponseDto;
import com.portfolio.ticketing.events.domain.event.EventStatus;

import java.time.Instant;
import java.util.UUID;

public record EventQueryResponse(UUID id, String name, String description, EventStatus status,
                                 Instant eventDate, long totalSeatsCount, Instant createdAt, Instant updatedAt,
                                 long version) {
    public static EventQueryResponse fromAppDto(EventQueryResponseDto dto) {
        return new EventQueryResponse(dto.id(), dto.name(), dto.description(), dto.status(), dto.eventDate(), dto.totalSeatsCount(), dto.createdAt(), dto.updatedAt(), dto.version());
    }
}
