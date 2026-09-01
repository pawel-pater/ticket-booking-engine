package com.portfolio.ticketing.booking_engine.domain;

import java.util.List;

public interface EventSeatRepository {
    List<EventSeat> findAllById(List<String> seatIds);

    void saveAll(List<EventSeat> seats);
}
