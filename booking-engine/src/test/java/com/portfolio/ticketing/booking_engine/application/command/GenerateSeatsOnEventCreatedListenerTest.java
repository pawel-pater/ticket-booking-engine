package com.portfolio.ticketing.booking_engine.application.command;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.ticketing.core.outbox.infrastructure.application.OutboxEventPublished;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.portfolio.ticketing.booking_engine.domain.seat.Seat;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatRepository;
import com.portfolio.ticketing.booking_engine.domain.shared.EventId;
import com.portfolio.ticketing.core.common.EventCreatedDomainEvent;

public class GenerateSeatsOnEventCreatedListenerTest {
    private final SeatRepository seatRepository = mock(SeatRepository.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final SeatGenerationOutboxHandler handler = new SeatGenerationOutboxHandler(
            seatRepository, objectMapper);

    @Test
    @SuppressWarnings("unchecked")
    void shouldGenerateAndSaveCorrectNumberOfSeatsWithCorrectNames() throws Exception {
        UUID eventId = UUID.randomUUID();
        int capacity = 45;
        EventCreatedDomainEvent domainEvent = new EventCreatedDomainEvent(eventId, capacity);

        String payload = objectMapper.writeValueAsString(domainEvent);

        OutboxEventPublished outboxEvent = new OutboxEventPublished(
                domainEvent.getClass().getSimpleName(),
                payload
        );

        handler.handle(outboxEvent);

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