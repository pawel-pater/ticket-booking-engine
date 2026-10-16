package com.portfolio.ticketing.events.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;

import com.portfolio.ticketing.events.application.command.CompleteEventHandler;
import com.portfolio.ticketing.events.domain.event.Event;
import com.portfolio.ticketing.events.domain.event.EventId;
import com.portfolio.ticketing.events.domain.event.EventRepository;
import com.portfolio.ticketing.events.domain.event.EventStatus;
import com.portfolio.ticketing.events.domain.event.exception.EventNotFoundException;
import com.portfolio.ticketing.events.domain.event.exception.EventStatusException;
import com.portfolio.ticketing.events.domain.event.exception.EventValidationException;

public class CompleteEventHandlerTest {
    private final EventRepository eventRepository = mock(EventRepository.class);
    private final Instant FIXED_NOW = Instant.parse("2026-01-01T12:00:00Z");
    private final Clock fixedClock = Clock.fixed(FIXED_NOW, ZoneId.of("UTC"));

    private final CompleteEventHandler handler = new CompleteEventHandler(eventRepository, fixedClock);

    @Test
    public void shouldCompleteEventSuccessfully() {
        UUID eventUuid = UUID.randomUUID();
        EventId eventId = new EventId(eventUuid);

        Instant pastEventDate = FIXED_NOW.minus(1, ChronoUnit.DAYS);

        Event event = Event.restore(eventId, EventStatus.PUBLISHED, pastEventDate, "", "", 50L, null);

        when(eventRepository.findById(eventId)).thenReturn(Optional.of(event));

        handler.handle(eventUuid);

        ArgumentCaptor<Event> eventCaptor = ArgumentCaptor.forClass(Event.class);
        verify(eventRepository, times(1)).save(eventCaptor.capture());

        assertThat(eventCaptor.getValue().getStatus()).isEqualTo(EventStatus.COMPLETED);
        assertThat(event.getStatus()).isEqualTo(EventStatus.COMPLETED);
    }

    @Test
    public void shouldThrowEventValidationException() {
        UUID eventUuid = UUID.randomUUID();
        EventId eventId = new EventId(eventUuid);
        Instant futureEventDate = FIXED_NOW.plus(2, ChronoUnit.DAYS);

        Event event = Event.restore(eventId, EventStatus.PUBLISHED, futureEventDate, "", "", 50L, null);

        when(eventRepository.findById(eventId)).thenReturn(Optional.of(event));

        assertThatThrownBy(() -> handler.handle(eventUuid)).isInstanceOf(EventValidationException.class)
                .hasMessage("cannot complete an event before it starts");

        verify(eventRepository, times(0)).save(any());
        assertThat(event.getStatus()).isEqualTo(EventStatus.PUBLISHED);
    }

    @Test
    public void shouldThrowNotFoundException() {
        UUID eventUuid = UUID.randomUUID();
        EventId eventId = new EventId(eventUuid);

        when(eventRepository.findById(eventId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(eventUuid)).isInstanceOf(EventNotFoundException.class)
                .hasMessage("event with id: " + eventUuid + " not found");
        verify(eventRepository, never()).save(any());
    }

    @ParameterizedTest
    @EnumSource(value = EventStatus.class, names = { "PUBLISHED" }, mode = EnumSource.Mode.EXCLUDE)
    public void shouldThrowEventStatusException(EventStatus invalidStatus) {
        UUID eventUuid = UUID.randomUUID();
        EventId eventId = new EventId(eventUuid);

        Event event = Event.restore(eventId, invalidStatus, Instant.now(), "", "", 50L, null);

        when(eventRepository.findById(eventId)).thenReturn(Optional.of(event));

        assertThatThrownBy(() -> handler.handle(eventUuid)).isInstanceOf(EventStatusException.class);
        verify(eventRepository, never()).save(any());
    }
}
