package com.portfolio.ticketing.events.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.portfolio.ticketing.events.domain.event.Event;
import com.portfolio.ticketing.events.domain.event.EventId;
import com.portfolio.ticketing.events.domain.event.EventStatus;
import com.portfolio.ticketing.events.domain.event.exception.EventNotEnoughSeatsException;
import com.portfolio.ticketing.events.domain.event.exception.EventStatusException;
import com.portfolio.ticketing.events.domain.event.exception.EventValidationException;

public class EventTest {

        @Test
        public void shouldCreateEventSuccessfully() {
                Instant eventDate = Instant.now();
                EventId eventId = new EventId(UUID.randomUUID());
                long seatsCount = 50L;

                Event createdEvent = Event.create(eventId, eventDate, seatsCount);

                assertThat(createdEvent.getId()).isEqualTo(eventId);
                assertThat(createdEvent.getStatus()).isEqualTo(EventStatus.DRAFT);
        }

        @Test
        public void shouldThrowExceptionWhenTotalSeatsCountIsLessThan1() {
                Instant eventDate = Instant.now();
                EventId eventId = new EventId(UUID.randomUUID());
                long seatsCount = 0;

                assertThatThrownBy(() -> Event.create(eventId, eventDate, seatsCount))
                                .isInstanceOf(EventValidationException.class)
                                .hasMessage("total seats count must be greater than zero");
        }

        @Test
        public void shouldRestoreEventSuccessfully() {
                EventId eventId = new EventId(UUID.randomUUID());
                Instant eventDate = Instant.now();

                Event restoredEvent = Event.restore(
                                eventId,
                                EventStatus.CANCELLED,
                                eventDate,
                                200L,
                                150L,
                                5L);

                assertThat(restoredEvent.getId()).isEqualTo(eventId);
                assertThat(restoredEvent.getStatus()).isEqualTo(EventStatus.CANCELLED);
                assertThat(restoredEvent.getTotalSeatsCount()).isEqualTo(200L);
                assertThat(restoredEvent.getAvailableSeatsCount()).isEqualTo(150L);
                assertThat(restoredEvent.getVersion()).isEqualTo(5L);
        }

        @Test
        public void shouldChangeStatusToPublishSuccessfully() {
                Instant eventDate = Instant.now();
                EventId eventId = new EventId(UUID.randomUUID());
                long seatsCount = 50L;

                Event createdEvent = Event.create(eventId, eventDate, seatsCount);

                createdEvent.publish();

                assertThat(createdEvent.getStatus()).isEqualTo(EventStatus.PUBLISHED);
        }

        @ParameterizedTest
        @EnumSource(value = EventStatus.class, names = { "DRAFT" }, mode = EnumSource.Mode.EXCLUDE)
        public void shouldNotChangeStatusAfterPublishWhenStatusIsIncorrect(EventStatus invalidStatus) {
                EventId eventId = new EventId(UUID.randomUUID());

                Event event = Event.restore(
                                eventId,
                                invalidStatus,
                                Instant.now(),
                                50L,
                                50L,
                                1L);

                assertThatThrownBy(() -> event.publish())
                                .isInstanceOf(EventStatusException.class)
                                .hasMessageContaining("only draft events can be published");
        }

        @Test
        public void shouldChangeStatusToCancelSuccessfully() {
                Instant eventDate = Instant.now();
                EventId eventId = new EventId(UUID.randomUUID());
                ;
                long seatsCount = 50L;

                Event createdEvent = Event.create(eventId, eventDate, seatsCount);

                createdEvent.publish();
                createdEvent.cancel();

                assertThat(createdEvent.getStatus()).isEqualTo(EventStatus.CANCELLED);
        }

        @ParameterizedTest
        @EnumSource(value = EventStatus.class, names = { "PUBLISHED" }, mode = EnumSource.Mode.EXCLUDE)
        public void shouldNotChangeStatusAfterCancelWhenStatusIsIncorrect(EventStatus invalidStatus) {
                EventId eventId = new EventId(UUID.randomUUID());

                Event event = Event.restore(
                                eventId,
                                invalidStatus,
                                Instant.now(),
                                50L,
                                50L,
                                1L);

                assertThatThrownBy(() -> event.cancel())
                                .isInstanceOf(EventStatusException.class)
                                .hasMessageContaining("only published events can be cancelled");
        }

        @Test
        public void shouldCompleteEventSuccessfully() {
                EventId eventId = new EventId(UUID.randomUUID());

                Instant eventDate = Instant.now();

                Event event = Event.restore(
                                eventId,
                                EventStatus.PUBLISHED,
                                eventDate,
                                50L,
                                50L,
                                1L);

                Instant completedTime = eventDate.plus(15, ChronoUnit.MINUTES);

                event.complete(completedTime);

                assertThat(event.getStatus()).isEqualTo(EventStatus.COMPLETED);
        }

        @ParameterizedTest
        @EnumSource(value = EventStatus.class, names = { "PUBLISHED" }, mode = EnumSource.Mode.EXCLUDE)
        public void shouldNotChangeStatusAfterCompleteWhenStatusIsIncorrect(EventStatus invalidStatus) {
                EventId eventId = new EventId(UUID.randomUUID());

                Event event = Event.restore(
                                eventId,
                                invalidStatus,
                                Instant.now(),
                                50L,
                                50L,
                                1L);

                assertThatThrownBy(() -> event.complete(Instant.now()))
                                .isInstanceOf(EventStatusException.class)
                                .hasMessageContaining("only published events can be completed");
        }

        @Test
        public void shouldNotChangeStatusAfterCompleteWhenTimeIsTooEarly() {
                EventId eventId = new EventId(UUID.randomUUID());

                Event event = Event.restore(
                                eventId,
                                EventStatus.PUBLISHED,
                                Instant.now().plus(10, ChronoUnit.MINUTES),
                                50L,
                                50L,
                                1L);

                assertThatThrownBy(() -> event.complete(Instant.now()))
                                .isInstanceOf(EventValidationException.class)
                                .hasMessageContaining("cannot complete an event before it starts");
        }

        @Test
        public void shouldReserveSeatsSuccessfully() {
                EventId eventId = new EventId(UUID.randomUUID());
                Event event = Event.restore(
                                eventId,
                                EventStatus.PUBLISHED,
                                Instant.now().plus(1, ChronoUnit.DAYS),
                                100L,
                                100L,
                                1L);

                event.reserveSeats(5L);

                assertThat(event.getAvailableSeatsCount()).isEqualTo(95L);
                assertThat(event.getTotalSeatsCount()).isEqualTo(100L);
        }

        @ParameterizedTest
        @EnumSource(value = EventStatus.class, names = { "PUBLISHED" }, mode = EnumSource.Mode.EXCLUDE)
        public void shouldThrowExceptionWhenReservingSeatsAndStatusIsIncorrect(EventStatus invalidStatus) {
                EventId eventId = new EventId(UUID.randomUUID());
                Event event = Event.restore(
                                eventId,
                                invalidStatus, Instant.now(), 50L, 50L, 1L);

                assertThatThrownBy(() -> event.reserveSeats(2L))
                                .isInstanceOf(EventStatusException.class)
                                .hasMessageContaining("only published events can reserve seats");
        }

        @Test
        public void shouldThrowExceptionWhenReservingLessThanOneSeat() {
                EventId eventId = new EventId(UUID.randomUUID());
                Event event = Event.restore(
                                eventId, EventStatus.PUBLISHED, Instant.now(), 50L, 50L, 1L);

                assertThatThrownBy(() -> event.reserveSeats(0L))
                                .isInstanceOf(EventValidationException.class)
                                .hasMessageContaining("cannot reserve less seats than 1");

                assertThatThrownBy(() -> event.reserveSeats(-5L))
                                .isInstanceOf(EventValidationException.class);
        }

        @Test
        public void shouldThrowExceptionWhenReservingMoreSeatsThanAvailable() {
                EventId eventId = new EventId(UUID.randomUUID());
                Event event = Event.restore(
                                eventId, EventStatus.PUBLISHED, Instant.now(), 50L, 10L, 1L);

                assertThatThrownBy(() -> event.reserveSeats(11L))
                                .isInstanceOf(EventNotEnoughSeatsException.class)
                                .hasMessageContaining("not enough available seats");
        }

}
