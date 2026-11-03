package com.portfolio.ticketing.events.application.query;


import com.portfolio.ticketing.core.common.dto.GlobalPageRequest;
import com.portfolio.ticketing.core.common.dto.GlobalPageResponse;
import com.portfolio.ticketing.core.common.exception.ResourceNotFoundException;
import com.portfolio.ticketing.events.application.query.dto.EventQueryFilterDto;
import com.portfolio.ticketing.events.application.query.dto.EventQueryResponseDto;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class EventQueryHandler {
    private final EventQueryRepository repository;

    public EventQueryHandler(EventQueryRepository queryRepository) {
        this.repository = queryRepository;
    }

    public GlobalPageResponse<EventQueryResponseDto> getMany(GlobalPageRequest<EventQueryFilterDto> appRequest) {
        long totalElements = repository.count(appRequest.filter());

        if (totalElements == 0) {
            return new GlobalPageResponse<>(List.of(), 0, 0, appRequest.page());
        }

        List<EventQueryResponseDto> content = repository.findMany(appRequest.filter(), appRequest.take(), appRequest.getOffset());
        int totalPages = (int) Math.ceil((double) totalElements / appRequest.take());

        return new GlobalPageResponse<>(content, totalElements, totalPages, appRequest.page());
    }

    public EventQueryResponseDto getOne(UUID id) {
        return this.repository.findOne(id).orElseThrow(() -> new ResourceNotFoundException("Event", id));
    }
}
