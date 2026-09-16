package com.portfolio.ticketing.booking_engine.domain.reservation;

import java.util.Optional;

public interface ReservationRepository {
    void save(Reservation reservation);

    Optional<Reservation> findById(ReservationId reservationId);
}
