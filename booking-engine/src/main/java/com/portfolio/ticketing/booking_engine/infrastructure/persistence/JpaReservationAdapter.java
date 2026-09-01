package com.portfolio.ticketing.booking_engine.infrastructure.persistence;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.portfolio.ticketing.booking_engine.domain.Reservation;
import com.portfolio.ticketing.booking_engine.domain.ReservationRepository;

@Component
public class JpaReservationAdapter implements ReservationRepository {
    private final SpringDataReservationRepository jpaRepository;

    public JpaReservationAdapter(SpringDataReservationRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void save(Reservation reservation) {
        ReservationEntity entity = new ReservationEntity(reservation.getReservationId(), reservation.getUserId(),
                reservation.getEventId(), reservation.getEventSeatIds(), reservation.getExpiredAt(),
                reservation.getStatus(), reservation.getVersion());

        jpaRepository.save(entity);
    }

    @Override
    public Optional<Reservation> findById(String id) {
        return jpaRepository.findById(id).map(entity -> Reservation.restore(entity.getId(), entity.getUserId(),
                entity.getEventId(), entity.getSeatIds(), entity.getExpiredAt(), entity.getStatus(),
                entity.getVersion()));
    }
}
