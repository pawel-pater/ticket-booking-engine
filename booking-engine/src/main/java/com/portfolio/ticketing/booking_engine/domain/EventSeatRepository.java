package com.portfolio.ticketing.booking_engine.domain;

import java.util.Set;

public interface EventSeatRepository {
    Set<EventSeat> findAllById(Set<String> seatIds);

    void saveAll(Set<EventSeat> seats);
}
