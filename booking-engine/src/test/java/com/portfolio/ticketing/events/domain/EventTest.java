package com.portfolio.ticketing.events.domain;

import com.portfolio.ticketing.events.domain.event.Event;
import com.portfolio.ticketing.events.domain.event.EventId;
import com.portfolio.ticketing.events.domain.event.EventStatus;
import com.portfolio.ticketing.events.domain.event.exception.EventNotYetStartedException;
import com.portfolio.ticketing.events.domain.event.exception.EventValidationException;
import com.portfolio.ticketing.events.domain.event.exception.InvalidEventStatusTransitionException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class EventTest {

    @Test
    public void shouldCreateEventSuccessfully() {
        Instant eventDate = Instant.now();
        EventId eventId = new EventId(UUID.randomUUID());
        long seatsCount = 50L;

        Event createdEvent = Event.create(eventId, eventDate, "name", "description", "location", seatsCount);

        assertThat(createdEvent.getId()).isEqualTo(eventId);
        assertThat(createdEvent.getStatus()).isEqualTo(EventStatus.DRAFT);
    }

    @Test
    public void shouldThrowExceptionWhenTotalSeatsCountIsLessThan1() {
        Instant eventDate = Instant.now();
        EventId eventId = new EventId(UUID.randomUUID());
        long seatsCount = 0;

        assertThatThrownBy(() -> Event.create(eventId, eventDate, "name", "description", "location", seatsCount))
                .isInstanceOf(EventValidationException.class)
                .hasMessage("total seats must be greater than zero");
    }

    @Test
    public void shouldRestoreEventSuccessfully() {
        EventId eventId = new EventId(UUID.randomUUID());
        Instant eventDate = Instant.now();

        Event restoredEvent = Event.restore(
                eventId,
                EventStatus.CANCELLED,
                eventDate,
                "", "", "",
                200L,
                5L);

        assertThat(restoredEvent.getId()).isEqualTo(eventId);
        assertThat(restoredEvent.getStatus()).isEqualTo(EventStatus.CANCELLED);
        assertThat(restoredEvent.getTotalSeatsCount()).isEqualTo(200L);
        assertThat(restoredEvent.getVersion()).isEqualTo(5L);
    }

    @Test
    public void shouldChangeStatusToPublishSuccessfully() {
        Instant eventDate = Instant.now();
        EventId eventId = new EventId(UUID.randomUUID());
        long seatsCount = 50L;

        Event createdEvent = Event.create(eventId, eventDate, "name", "description", "location", seatsCount);

        createdEvent.publish();

        assertThat(createdEvent.getStatus()).isEqualTo(EventStatus.PUBLISHED);
    }

    @ParameterizedTest
    @EnumSource(value = EventStatus.class, names = {"DRAFT"}, mode = EnumSource.Mode.EXCLUDE)
    public void shouldNotChangeStatusAfterPublishWhenStatusIsIncorrect(EventStatus invalidStatus) {
        EventId eventId = new EventId(UUID.randomUUID());

        Event event = Event.restore(
                eventId,
                invalidStatus,
                Instant.now(),
                "name", "description", "location",
                50L,
                1L);

        assertThatThrownBy(() -> event.publish())
                .isInstanceOf(InvalidEventStatusTransitionException.class)
                .hasMessageContaining(String.format("cannot change status from %s to %s", invalidStatus, EventStatus.PUBLISHED));
    }

    @Test
    public void shouldChangeStatusToCancelSuccessfully() {
        Instant eventDate = Instant.now();
        EventId eventId = new EventId(UUID.randomUUID());
        ;
        long seatsCount = 50L;

        Event createdEvent = Event.create(eventId, eventDate, "name", "description", "location", seatsCount);

        createdEvent.publish();
        createdEvent.cancel();

        assertThat(createdEvent.getStatus()).isEqualTo(EventStatus.CANCELLED);
    }

    @ParameterizedTest
    @EnumSource(value = EventStatus.class, names = {"PUBLISHED"}, mode = EnumSource.Mode.EXCLUDE)
    public void shouldNotChangeStatusAfterCancelWhenStatusIsIncorrect(EventStatus invalidStatus) {
        EventId eventId = new EventId(UUID.randomUUID());

        Event event = Event.restore(
                eventId,
                invalidStatus,
                Instant.now(),
                "name", "description", "location",
                50L,
                1L);

        assertThatThrownBy(() -> event.cancel())
                .isInstanceOf(InvalidEventStatusTransitionException.class)
                .hasMessageContaining(String.format("cannot change status from %s to %s", invalidStatus, EventStatus.CANCELLED));
    }

    @Test
    public void shouldCompleteEventSuccessfully() {
        EventId eventId = new EventId(UUID.randomUUID());

        Instant eventDate = Instant.now();

        Event event = Event.restore(
                eventId,
                EventStatus.PUBLISHED,
                eventDate,
                "name", "description", "location",
                50L,
                1L);

        Instant completedTime = eventDate.plus(15, ChronoUnit.MINUTES);

        event.complete(completedTime);

        assertThat(event.getStatus()).isEqualTo(EventStatus.COMPLETED);
    }

    @ParameterizedTest
    @EnumSource(value = EventStatus.class, names = {"PUBLISHED"}, mode = EnumSource.Mode.EXCLUDE)
    public void shouldNotChangeStatusAfterCompleteWhenStatusIsIncorrect(EventStatus invalidStatus) {
        EventId eventId = new EventId(UUID.randomUUID());

        Event event = Event.restore(
                eventId,
                invalidStatus,
                Instant.now(),
                "name", "description", "location",
                50L,
                1L);

        assertThatThrownBy(() -> event.complete(Instant.now()))
                .isInstanceOf(InvalidEventStatusTransitionException.class)
                .hasMessageContaining(String.format("cannot change status from %s to %s", invalidStatus, EventStatus.COMPLETED));
    }

    @Test
    public void shouldNotChangeStatusAfterCompleteWhenTimeIsTooEarly() {
        EventId eventId = new EventId(UUID.randomUUID());

        Event event = Event.restore(
                eventId,
                EventStatus.PUBLISHED,
                Instant.now().plus(10, ChronoUnit.MINUTES),
                "name", "description", "location",
                50L,
                1L);

        assertThatThrownBy(() -> event.complete(Instant.now()))
                .isInstanceOf(EventNotYetStartedException.class)
                .hasMessageContaining(String.format("event with id %s cannot be completed before it starts", eventId.value()));
    }
}
