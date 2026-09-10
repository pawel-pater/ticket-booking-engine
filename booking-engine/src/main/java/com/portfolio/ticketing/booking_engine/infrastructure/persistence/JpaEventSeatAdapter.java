package com.portfolio.ticketing.booking_engine.infrastructure.persistence;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.portfolio.ticketing.booking_engine.domain.EventSeat;
import com.portfolio.ticketing.booking_engine.domain.EventSeatRepository;

@Component
public class JpaEventSeatAdapter implements EventSeatRepository {
    private final SpringDataEventSeatRepository jpaRepository;

    public JpaEventSeatAdapter(SpringDataEventSeatRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    @SuppressWarnings("null")
    public Set<EventSeat> findAllById(Set<String> seatIds) {
        List<EventSeatEntity> entities = this.jpaRepository.findAllById(seatIds);

        return entities.stream().map(entity -> EventSeat.restore(entity.getId(), entity.getSeatNumber(),
                entity.getEventId(), entity.getStatus(), entity.getReservationId(), entity.getVersion()))
                .collect(Collectors.toSet());
    }

    @Override
    @SuppressWarnings("null")
    public void saveAll(Set<EventSeat> seats) {
        Set<EventSeatEntity> entities = seats.stream().map(seat -> new EventSeatEntity(seat.getSeatId(),
                seat.getSeatNumber(), seat.getEventId(), seat.getStatus(), seat.getLockedByReservationId(),
                seat.getVersion())).collect(Collectors.toSet());

        jpaRepository.saveAll(entities);
    }
}
