package com.portfolio.ticketing.booking_engine.infrastructure.web;

import com.portfolio.ticketing.booking_engine.application.query.reservation.ReservationQueryHandler;
import com.portfolio.ticketing.booking_engine.application.query.reservation.dto.ReservationQueryFilterDto;
import com.portfolio.ticketing.booking_engine.application.query.reservation.dto.ReservationQueryResponseDto;
import com.portfolio.ticketing.booking_engine.application.query.reservation.dto.ReservationQuerySimpleResponseDto;
import com.portfolio.ticketing.booking_engine.infrastructure.web.dto.query.ReservationQueryRequest;
import com.portfolio.ticketing.booking_engine.infrastructure.web.dto.query.ReservationQueryResponse;
import com.portfolio.ticketing.booking_engine.infrastructure.web.dto.query.ReservationQuerySimpleResponse;
import com.portfolio.ticketing.core.common.dto.GlobalPageRequest;
import com.portfolio.ticketing.core.common.dto.GlobalPageResponse;
import com.portfolio.ticketing.core.security.SecurityUserContext;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reservations")
public class ReservationQueryController {
    private final ReservationQueryHandler queryHandler;

    public ReservationQueryController(ReservationQueryHandler queryHandler) {
        this.queryHandler = queryHandler;
    }

    @GetMapping
    public GlobalPageResponse<ReservationQuerySimpleResponse> getMany(@AuthenticationPrincipal SecurityUserContext ctx, @ModelAttribute ReservationQueryRequest request, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int take) {
        ReservationQueryFilterDto appFilter = request.toAppDto();
        var appRequest = new GlobalPageRequest<>(appFilter, page, take);

        GlobalPageResponse<ReservationQuerySimpleResponseDto> appResult = queryHandler.getMany(ctx.id(), appRequest);

        return appResult.map(ReservationQuerySimpleResponse::fromAppDto);
    }

    @GetMapping("/{id}")
    public ReservationQueryResponse getOne(@PathVariable("id") UUID id, @AuthenticationPrincipal SecurityUserContext ctx) {
        ReservationQueryResponseDto reservation = queryHandler.getOne(id, ctx.id());

        return ReservationQueryResponse.fromAppDto(reservation);
    }
}
