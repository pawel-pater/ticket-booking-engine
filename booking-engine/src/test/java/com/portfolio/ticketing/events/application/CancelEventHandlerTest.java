package com.portfolio.ticketing.events.application;

import com.portfolio.ticketing.events.application.command.CancelEventHandler;
import com.portfolio.ticketing.events.domain.event.Event;
import com.portfolio.ticketing.events.domain.event.EventId;
import com.portfolio.ticketing.events.domain.event.EventRepository;
import com.portfolio.ticketing.events.domain.event.EventStatus;
import com.portfolio.ticketing.events.domain.event.exception.EventNotFoundException;
import com.portfolio.ticketing.events.domain.event.exception.InvalidEventStatusTransitionException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class CancelEventHandlerTest {
    private final EventRepository eventRepository = mock(EventRepository.class);

    private final CancelEventHandler handler = new CancelEventHandler(eventRepository);

    @Test
    public void shouldCancelEvent() {
        UUID eventUuid = UUID.randomUUID();
        EventId eventId = new EventId(eventUuid);

        Event event = Event.restore(eventId, EventStatus.PUBLISHED, Instant.now(), "", "", "",50L, null);

        when(eventRepository.findById(eventId)).thenReturn(Optional.of(event));

        handler.handle(eventUuid);

        ArgumentCaptor<Event> eventCaptor = ArgumentCaptor.forClass(Event.class);
        verify(eventRepository, times(1)).save(eventCaptor.capture());
        assertThat(eventCaptor.getValue().getStatus()).isEqualTo(EventStatus.CANCELLED);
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
    @EnumSource(value = EventStatus.class, names = {"PUBLISHED"}, mode = EnumSource.Mode.EXCLUDE)
    public void shouldThrowEventStatusException(EventStatus invalidStatus) {
        UUID eventUuid = UUID.randomUUID();
        EventId eventId = new EventId(eventUuid);

        Event event = Event.restore(eventId, invalidStatus, Instant.now(), "", "", "",50L, null);

        when(eventRepository.findById(eventId)).thenReturn(Optional.of(event));

        assertThatThrownBy(() -> handler.handle(eventUuid)).isInstanceOf(InvalidEventStatusTransitionException.class);
        verify(eventRepository, never()).save(any());
    }
}
