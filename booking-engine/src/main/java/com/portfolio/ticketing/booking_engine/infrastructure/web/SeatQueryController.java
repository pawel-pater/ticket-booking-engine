package com.portfolio.ticketing.booking_engine.infrastructure.web;

import com.portfolio.ticketing.booking_engine.application.query.seat.SeatQueryHandler;
import com.portfolio.ticketing.booking_engine.application.query.seat.dto.SeatQueryResponseDto;
import com.portfolio.ticketing.booking_engine.infrastructure.web.dto.query.SeatQueryResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/seats")
public class SeatQueryController {
    private final SeatQueryHandler handler;

    public SeatQueryController(SeatQueryHandler handler) {
        this.handler = handler;
    }

    @GetMapping("event/{eventId}")
    List<SeatQueryResponse> getSeatsByEventId(@PathVariable("eventId") UUID eventId) {
        List<SeatQueryResponseDto> seats = handler.getSeatsByEventId(eventId);

        return seats.stream().map(SeatQueryResponse::fromAppDto).toList();
    }
}
