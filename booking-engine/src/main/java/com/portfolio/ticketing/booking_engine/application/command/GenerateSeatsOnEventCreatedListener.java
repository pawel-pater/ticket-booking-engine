package com.portfolio.ticketing.booking_engine.application.command;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.portfolio.ticketing.booking_engine.domain.seat.Seat;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatId;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatRepository;
import com.portfolio.ticketing.booking_engine.domain.shared.EventId;
import com.portfolio.ticketing.core.common.EventCreatedIntegrationEvent;

@Component
public class GenerateSeatsOnEventCreatedListener {
    private final SeatRepository seatRepository;

    public GenerateSeatsOnEventCreatedListener(SeatRepository seatRepository) {
        this.seatRepository = seatRepository;
    }

    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    public void on(EventCreatedIntegrationEvent event) {
        EventId eventId = new EventId(event.eventId());
        int seatsPerRow = 20;

        int initialCapacity = (int) (event.capacity() / 0.75f) + 1;
        Set<Seat> seatsToSave = new HashSet<>(initialCapacity);

        for (int i = 1; i <= event.capacity(); i++) {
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
