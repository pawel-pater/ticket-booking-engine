package com.portfolio.ticketing.booking_engine.application.command;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.ticketing.booking_engine.domain.seat.Seat;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatId;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatRepository;
import com.portfolio.ticketing.booking_engine.domain.shared.EventId;
import com.portfolio.ticketing.core.common.EventCreatedDomainEvent;
import com.portfolio.ticketing.core.outbox.infrastructure.application.OutboxEventPublished;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Component
public class SeatGenerationOutboxHandler {
    private final SeatRepository seatRepository;
    private final ObjectMapper objectMapper;

    public SeatGenerationOutboxHandler(SeatRepository seatRepository, ObjectMapper objectMapper) {
        this.seatRepository = seatRepository;
        this.objectMapper = objectMapper;
    }


    @EventListener(condition = "#event.eventType === 'EventCreatedDomainEvent'")
    public void handle(OutboxEventPublished event) throws JsonProcessingException {
        EventCreatedDomainEvent domainEvent = objectMapper.readValue(
                event.payload(), EventCreatedDomainEvent.class);

        if (seatRepository.existsByEventId(domainEvent.eventId())) {
            return;
        }

        EventId eventId = new EventId(domainEvent.eventId());
        int seatsPerRow = 20;

        int initialCapacity = (int) (domainEvent.capacity() / 0.75f) + 1;
        Set<Seat> seatsToSave = new HashSet<>(initialCapacity);

        for (int i = 1; i <= domainEvent.capacity(); i++) {
            int rowIndex = (i - 1) / seatsPerRow;
            char rowLetter = (char) ('A' + (rowIndex % 26));
            int seatNumberInRow = ((i - 1) % seatsPerRow) + 1;
            String seatName = rowLetter + String.valueOf(seatNumberInRow);

            SeatId seatId = new SeatId(UUID.randomUUID());
            Seat seat = Seat.create(seatId, eventId, seatName);
            seatsToSave.add(seat);
        }

        seatRepository.saveAll(seatsToSave);
    }
}
