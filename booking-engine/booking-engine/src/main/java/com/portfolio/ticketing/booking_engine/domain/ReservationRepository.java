package com.portfolio.ticketing.booking_engine.domain;

import java.util.Optional;

public interface ReservationRepository {
    void save(Reservation reservation);

    Optional<Reservation> findById(String reservationId);
}
