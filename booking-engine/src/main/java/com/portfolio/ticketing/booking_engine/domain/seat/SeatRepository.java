package com.portfolio.ticketing.booking_engine.domain.seat;

import java.util.Set;

public interface SeatRepository {
    Set<Seat> findAllById(Set<SeatId> seatIds);

    void saveAll(Set<Seat> seats);
}
