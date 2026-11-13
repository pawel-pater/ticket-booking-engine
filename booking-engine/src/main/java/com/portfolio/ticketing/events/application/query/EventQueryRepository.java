package com.portfolio.ticketing.events.application.query;

import com.portfolio.ticketing.events.application.query.dto.EventQueryFilterDto;
import com.portfolio.ticketing.events.application.query.dto.EventQueryResponseDto;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EventQueryRepository {
    long count(EventQueryFilterDto filter);

    List<EventQueryResponseDto> findMany(EventQueryFilterDto filter, int limit, int offset);

    Optional<EventQueryResponseDto> findOne(UUID id);

    List<UUID> getEventIdListsByFilters(EventQueryFilterDto filter);
}
