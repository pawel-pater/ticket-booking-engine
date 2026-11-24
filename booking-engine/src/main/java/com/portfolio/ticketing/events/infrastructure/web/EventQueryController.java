package com.portfolio.ticketing.events.infrastructure.web;


import com.portfolio.ticketing.core.common.dto.GlobalPageRequest;
import com.portfolio.ticketing.core.common.dto.GlobalPageResponse;
import com.portfolio.ticketing.core.security.SecurityUserContext;
import com.portfolio.ticketing.events.application.query.EventQueryHandler;
import com.portfolio.ticketing.events.application.query.dto.EventQueryFilterDto;
import com.portfolio.ticketing.events.application.query.dto.EventQueryResponseDto;
import com.portfolio.ticketing.events.infrastructure.web.dto.query.EventQueryRequest;
import com.portfolio.ticketing.events.infrastructure.web.dto.query.EventQueryResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/events")
public class EventQueryController {
    private final EventQueryHandler queryHandler;

    public EventQueryController(EventQueryHandler queryHandler) {
        this.queryHandler = queryHandler;
    }

    @GetMapping
    public GlobalPageResponse<EventQueryResponse> getMany(@ModelAttribute EventQueryRequest webRequest,
                                                          @RequestParam(defaultValue = "0") int page,
                                                          @RequestParam(required = false) String sortBy,
                                                          @RequestParam(required = false) GlobalPageRequest.SortDirection direction,
                                                          @RequestParam(defaultValue = "10") int take, @AuthenticationPrincipal SecurityUserContext ctx) {

        EventQueryFilterDto appFilter = webRequest.toAppDto();
        var appRequest = new GlobalPageRequest<>(appFilter, page, take, sortBy, direction);

        GlobalPageResponse<EventQueryResponseDto> appResult = queryHandler.getMany(appRequest, ctx);

        return appResult.map(EventQueryResponse::fromAppDto);
    }

    @GetMapping("/{id}")
    public EventQueryResponse getOne(@PathVariable("id") UUID id) {
        EventQueryResponseDto appResult = queryHandler.getOne(id);

        return EventQueryResponse.fromAppDto(appResult);
    }
}
