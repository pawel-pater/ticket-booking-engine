package com.portfolio.ticketing.booking_engine.infrastructure.persistence;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.portfolio.ticketing.booking_engine.domain.reservation.Reservation;
import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationId;
import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationRepository;
import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationStatus;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatId;
import com.portfolio.ticketing.booking_engine.domain.shared.EventId;
import com.portfolio.ticketing.booking_engine.domain.shared.UserId;

@Component
public class JpaReservationAdapter implements ReservationRepository {
    private final SpringDataReservationRepository jpaRepository;

    public JpaReservationAdapter(SpringDataReservationRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void save(Reservation reservation) {
        UUID reservationId = reservation.getReservationId().value();
        UUID userId = reservation.getUserId().value();
        UUID eventId = reservation.getEventId().value();
        Set<UUID> seatIds = reservation.getSeatIds().stream().map(seat -> seat.value()).collect(Collectors.toSet());
        Instant expiredAt = reservation.getExpiredAt();
        ReservationStatus status = reservation.getStatus();
        Long version = reservation.getVersion();

        ReservationEntity entity = new ReservationEntity(reservationId, userId,
                eventId, seatIds, expiredAt,
                status, version);

        jpaRepository.save(entity);
    }

    @Override
    public Optional<Reservation> findById(ReservationId id) {
        return jpaRepository.findById(id.value()).map(entity -> {

            ReservationId reservationId = new ReservationId(entity.getId());
            UserId userId = new UserId(entity.getUserId());
            EventId eventId = new EventId(entity.getEventId());
            Set<SeatId> seatIds = entity.getSeatIds().stream().map(seat -> new SeatId(seat))
                    .collect(Collectors.toSet());
            ReservationStatus status = entity.getStatus();
            Instant expiredAt = entity.getExpiredAt();
            Long version = entity.getVersion();

            return Reservation.restore(reservationId, userId,
                    eventId, seatIds, expiredAt, status,
                    version);
        });
    }
}
