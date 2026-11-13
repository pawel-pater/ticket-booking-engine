package com.portfolio.ticketing.booking_engine.application.query.seat;

import com.portfolio.ticketing.booking_engine.application.query.seat.dto.SeatQueryResponseDto;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class SeatQueryHandler {
    private final SeatQueryRepository repository;

    public SeatQueryHandler(SeatQueryRepository repository) {
        this.repository = repository;
    }

    public List<SeatQueryResponseDto> getSeatsByEventId(UUID eventId) {
        return repository.getSeatsByEventId(eventId);
    }
}
