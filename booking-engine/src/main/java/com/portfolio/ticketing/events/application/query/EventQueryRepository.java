package com.portfolio.ticketing.events.application.query;

import com.portfolio.ticketing.core.common.dto.GlobalPageRequest;
import com.portfolio.ticketing.events.application.query.dto.EventQueryFilterDto;
import com.portfolio.ticketing.events.application.query.dto.EventQueryResponseDto;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EventQueryRepository {
    long count(EventQueryFilterDto filter);

    List<EventQueryResponseDto> findMany(EventQueryFilterDto effectiveFilter,
                                                GlobalPageRequest<EventQueryFilterDto> pageRequest);

    Optional<EventQueryResponseDto> findOne(UUID id);

    List<UUID> getEventIdListsByFilters(EventQueryFilterDto filter);
}
