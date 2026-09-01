package com.portfolio.ticketing.booking_engine.infrastructure.persistence;

import java.util.List;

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
    public List<EventSeat> findAllById(List<String> seatIds) {
        List<EventSeatEntity> entities = this.jpaRepository.findAllById(seatIds);

        return entities.stream().map(entity -> EventSeat.restore(entity.getId(), entity.getSeatNumber(),
                entity.getEventId(), entity.getStatus(), entity.getReservationId(), entity.getVersion())).toList();
    }

    @Override
    public void saveAll(List<EventSeat> seats) {
        List<EventSeatEntity> entities = seats.stream().map(seat -> new EventSeatEntity(seat.getSeatId(),
                seat.getSeatNumber(), seat.getEventId(), seat.getStatus(), seat.getLockedByReservationId(),
                seat.getVersion())).toList();

        jpaRepository.saveAll(entities);
    }
}
