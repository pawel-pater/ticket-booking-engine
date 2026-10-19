package com.portfolio.ticketing.booking_engine.application.command;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.portfolio.ticketing.booking_engine.domain.seat.Seat;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatRepository;
import com.portfolio.ticketing.booking_engine.domain.shared.EventId;
import com.portfolio.ticketing.core.common.EventCreatedIntegrationEvent;

public class GenerateSeatsOnEventCreatedListenerTest {

    private final SeatRepository seatRepository = mock(SeatRepository.class);
    private final GenerateSeatsOnEventCreatedListener listener = new GenerateSeatsOnEventCreatedListener(
            seatRepository);

    @Test
    @SuppressWarnings("unchecked")
    void shouldGenerateAndSaveCorrectNumberOfSeatsWithCorrectNames() {

        UUID eventId = UUID.randomUUID();
        int capacity = 45;
        EventCreatedIntegrationEvent event = new EventCreatedIntegrationEvent(eventId, capacity);

        listener.on(event);

        ArgumentCaptor<Set<Seat>> captor = ArgumentCaptor.forClass(Set.class);
        verify(seatRepository, times(1)).saveAll(captor.capture());

        Set<Seat> savedSeats = captor.getValue();

        assertThat(savedSeats).hasSize(capacity);

        assertThat(savedSeats).allMatch(seat -> seat.getEventId().equals(new EventId(eventId)));

        List<String> seatNames = savedSeats.stream()
                .map(Seat::getSeatNumber)
                .collect(Collectors.toList());

        assertThat(seatNames)
                .contains("A1", "A20")
                .contains("B1", "B20")
                .contains("C1", "C5")
                .doesNotContain("A21")
                .doesNotContain("C6");
    }
}