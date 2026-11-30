package com.portfolio.ticketing.booking_engine.infrastructure.persistence;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationId;
import com.portfolio.ticketing.booking_engine.domain.seat.Seat;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatId;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatRepository;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatStatus;
import com.portfolio.ticketing.booking_engine.domain.shared.EventId;

@Component
public class JpaSeatAdapter implements SeatRepository {
    private final SpringDataSeatRepository jpaRepository;

    public JpaSeatAdapter(SpringDataSeatRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    @SuppressWarnings("null")
    public Set<Seat> findAllById(Set<SeatId> seatIds) {
        List<SeatEntity> entities = this.jpaRepository
                .findAllById(seatIds.stream().map(SeatId::value).collect(Collectors.toSet()));

        return entities.stream().map(entity -> {
            SeatId seatId = new SeatId(entity.getId());
            EventId eventId = new EventId(entity.getEventId());
            String seatNumber = entity.getSeatNumber();
            SeatStatus status = entity.getStatus();
            ReservationId reservationId = entity.getReservationId() != null
                    ? new ReservationId(entity.getReservationId())
                    : null;
            Long version = entity.getVersion();

            return Seat.restore(seatId, eventId, seatNumber, status, reservationId, version);
        }).collect(Collectors.toSet());
    }

    @Override
    @SuppressWarnings("null")
    public void saveAll(Set<Seat> seats) {
        Set<SeatEntity> entities = seats.stream().map(seat -> {
            UUID seatId = seat.getSeatId().value();
            UUID eventId = seat.getEventId().value();
            UUID reservationId = seat.getLockedByReservationId() != null
                    ? seat.getLockedByReservationId().value()
                    : null;
            SeatStatus status = seat.getStatus();
            Long version = seat.getVersion();
            String seatNumber = seat.getSeatNumber();

            return new SeatEntity(seatId, eventId, seatNumber, reservationId, status, version);
        }).collect(Collectors.toSet());

        jpaRepository.saveAll(entities);
    }

    @Override
    public boolean existsByEventId(UUID eventId) {
        return jpaRepository.existsByEventId(eventId);
    }
}
