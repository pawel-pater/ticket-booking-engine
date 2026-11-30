package com.portfolio.ticketing.booking_engine.domain.seat;

import java.util.Set;
import java.util.UUID;

public interface SeatRepository {
    Set<Seat> findAllById(Set<SeatId> seatIds);

    void saveAll(Set<Seat> seats);

    boolean existsByEventId(UUID eventId);
}
