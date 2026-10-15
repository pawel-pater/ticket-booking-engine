package com.portfolio.ticketing.booking_engine.application.command;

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
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.portfolio.ticketing.booking_engine.application.command.dto.CreateReservationCommand;
import com.portfolio.ticketing.booking_engine.application.port.EventBookingPort;
import com.portfolio.ticketing.booking_engine.domain.reservation.Reservation;
import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationId;
import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationRepository;
import com.portfolio.ticketing.booking_engine.domain.reservation.exception.ReservationEmptySeatsException;
import com.portfolio.ticketing.booking_engine.domain.seat.Seat;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatId;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatRepository;
import com.portfolio.ticketing.booking_engine.domain.seat.exception.SeatNotFoundException;
import com.portfolio.ticketing.booking_engine.domain.seat.exception.SeatStatusException;
import com.portfolio.ticketing.booking_engine.domain.shared.EventId;
import com.portfolio.ticketing.booking_engine.domain.shared.UserId;

class CreateReservationCommandHandlerTest {

        private final ReservationRepository reservationRepository = mock(ReservationRepository.class);
        private final SeatRepository seatRepository = mock(SeatRepository.class);
        private final EventBookingPort eventBookingPort = mock(EventBookingPort.class);
        private final Clock clock = mock(Clock.class);
        private final CreateReservationCommandHandler handler = new CreateReservationCommandHandler(
                        reservationRepository,
                        seatRepository, eventBookingPort, clock);

        @Test
        void shouldCreateAndSaveNewReservation() {
                UUID eventId = UUID.randomUUID();
                UUID userId = UUID.randomUUID();
                UUID seatId1 = UUID.randomUUID();
                UUID seatId2 = UUID.randomUUID();

                Seat seat1 = Seat.create(new SeatId(seatId1), new EventId(eventId));
                Seat seat2 = Seat.create(new SeatId(seatId2), new EventId(eventId));
                Set<UUID> seatIds = Set.of(seatId1, seatId2);
                Set<SeatId> domainSeatIds = Set.of(new SeatId(seatId1), new SeatId(seatId2));

                CreateReservationCommand command = new CreateReservationCommand(userId, eventId, seatIds);
                Set<Seat> seatsFromDatabase = Set.of(seat1, seat2);

                when(seatRepository.findAllById(domainSeatIds)).thenReturn(seatsFromDatabase);
                when(clock.instant()).thenReturn(Instant.now());
                when(clock.getZone()).thenReturn(Clock.systemUTC().getZone());

                UUID createdId = handler.handle(command);

                ArgumentCaptor<Reservation> captor = ArgumentCaptor.forClass(Reservation.class);
                verify(reservationRepository, times(1)).save(captor.capture());

                Reservation savedReservation = captor.getValue();
                assertThat(savedReservation.getUserId()).isEqualTo(new UserId(userId));
                assertThat(savedReservation.getEventId()).isEqualTo(new EventId(eventId));
                assertThat(savedReservation.getSeatIds()).containsExactlyInAnyOrderElementsOf(domainSeatIds);
                assertThat(createdId).isEqualTo(savedReservation.getReservationId().value());

                verify(seatRepository, times(1)).saveAll(seatsFromDatabase);
        }

        @Test
        void shouldThrowSeatStatusExceptionWhenSeatIsAlreadyLocked() {
                UUID eventId = UUID.randomUUID();
                UUID userId = UUID.randomUUID();
                UUID seatId1 = UUID.randomUUID();
                UUID seatId2 = UUID.randomUUID();

                Seat seat1 = Seat.create(new SeatId(seatId1), new EventId(eventId));
                Seat seat2 = Seat.create(new SeatId(seatId2), new EventId(eventId));
                Set<UUID> seatIds = Set.of(seatId1, seatId2);
                Set<SeatId> domainSeatIds = Set.of(new SeatId(seatId1), new SeatId(seatId2));

                CreateReservationCommand command = new CreateReservationCommand(userId, eventId, seatIds);

                ReservationId previousReservationId = new ReservationId(UUID.randomUUID());
                seat2.lockFor(previousReservationId, new EventId(eventId));

                when(clock.instant()).thenReturn(Instant.now());
                when(clock.getZone()).thenReturn(Clock.systemUTC().getZone());
                when(seatRepository.findAllById(domainSeatIds)).thenReturn(Set.of(seat1, seat2));

                assertThatThrownBy(() -> handler.handle(command))
                                .isInstanceOf(SeatStatusException.class);

                verify(reservationRepository, never()).save(any());
                verify(seatRepository, never()).saveAll(any());
        }

        @Test
        void shouldThrowSeatNotFoundExceptionWhenSeatDoesNotExist() {
                UUID eventId = UUID.randomUUID();
                UUID userId = UUID.randomUUID();
                UUID seatId1 = UUID.randomUUID();
                UUID randomId = UUID.randomUUID();

                Seat seat1 = Seat.create(new SeatId(seatId1), new EventId(eventId));
                Set<UUID> seatIds = Set.of(seatId1, randomId);
                Set<SeatId> domainSeatIds = Set.of(new SeatId(seatId1), new SeatId(randomId));

                CreateReservationCommand command = new CreateReservationCommand(userId, eventId, seatIds);

                when(clock.instant()).thenReturn(Instant.now());
                when(clock.getZone()).thenReturn(Clock.systemUTC().getZone());
                when(seatRepository.findAllById(domainSeatIds)).thenReturn(Set.of(seat1));

                assertThatThrownBy(() -> handler.handle(command))
                                .isInstanceOf(SeatNotFoundException.class);

                verify(reservationRepository, never()).save(any());
        }

        @Test
        void shouldThrowExceptionWhenSeatsDoNotBelongToEvent() {
                UUID userId = UUID.randomUUID();
                UUID requestedEventId = UUID.randomUUID();
                UUID differentEventId = UUID.randomUUID();
                UUID seatId1 = UUID.randomUUID();
                UUID seatId2 = UUID.randomUUID();

                Seat seat1 = Seat.create(new SeatId(seatId1), new EventId(requestedEventId));
                Seat seat2 = Seat.create(new SeatId(seatId2), new EventId(differentEventId));

                Set<UUID> seatIds = Set.of(seatId1, seatId2);
                Set<SeatId> domainSeatIds = Set.of(new SeatId(seatId1), new SeatId(seatId2));

                CreateReservationCommand command = new CreateReservationCommand(userId, requestedEventId, seatIds);

                when(clock.instant()).thenReturn(Instant.now());
                when(clock.getZone()).thenReturn(Clock.systemUTC().getZone());
                when(seatRepository.findAllById(domainSeatIds)).thenReturn(Set.of(seat1, seat2));

                assertThatThrownBy(() -> handler.handle(command))
                                .isInstanceOf(SeatStatusException.class)
                                .hasMessage("seat " + seatId2 + " does not belong to this event "
                                                + requestedEventId.toString());
        }

        @Test
        void shouldThrowEmptyReservationSeatsException() {
                CreateReservationCommand createCommand = new CreateReservationCommand(UUID.randomUUID(),
                                UUID.randomUUID(), Set.of());
                assertThatThrownBy(() -> handler.handle(createCommand))
                                .isInstanceOf(ReservationEmptySeatsException.class);
        }

        @Test
        void shouldThrowEmptyReservationSeatsExceptionWhenSeatIdsIsNull() {
                CreateReservationCommand createCommand = new CreateReservationCommand(
                                UUID.randomUUID(),
                                UUID.randomUUID(),
                                null);

                assertThatThrownBy(() -> handler.handle(createCommand))
                                .isInstanceOf(ReservationEmptySeatsException.class);

                verify(reservationRepository, never()).save(any());
        }
}