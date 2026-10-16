package com.portfolio.ticketing.booking_engine.application.command;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.portfolio.ticketing.TestClock;
import com.portfolio.ticketing.booking_engine.application.command.dto.CancelReservationCommand;
import com.portfolio.ticketing.booking_engine.domain.reservation.Reservation;
import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationId;
import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationRepository;
import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationStatus;
import com.portfolio.ticketing.booking_engine.domain.reservation.exception.ReservationNotFoundException;
import com.portfolio.ticketing.booking_engine.domain.reservation.exception.ReservationOwnershipException;
import com.portfolio.ticketing.booking_engine.domain.reservation.exception.ReservationStatusException;
import com.portfolio.ticketing.booking_engine.domain.seat.Seat;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatId;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatRepository;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatStatus;
import com.portfolio.ticketing.booking_engine.domain.seat.exception.SeatStatusException;
import com.portfolio.ticketing.booking_engine.domain.shared.EventId;
import com.portfolio.ticketing.booking_engine.domain.shared.UserId;

public class CancelReservationCommandHandlerTest {

        private final ReservationRepository reservationRepository = mock(ReservationRepository.class);
        private final SeatRepository seatRepository = mock(SeatRepository.class);
        private final TestClock clock = new TestClock();
        private final CancelReservationCommandHandler handler = new CancelReservationCommandHandler(
                        reservationRepository,
                        seatRepository);

        @Test
        public void shouldCancelPendingReservationAndReleaseLockedSeats() {
                UUID userId = UUID.randomUUID();
                UUID eventId = UUID.randomUUID();
                SeatId seatId1 = new SeatId(UUID.randomUUID());
                SeatId seatId2 = new SeatId(UUID.randomUUID());
                Set<SeatId> seatIds = Set.of(seatId1, seatId2);

                Reservation reservation = Reservation.create(new UserId(userId), new EventId(eventId), seatIds,
                                clock.instant());
                ReservationId reservationId = reservation.getReservationId();

                Seat seat1 = Seat.create(seatId1, new EventId(eventId), "A1");
                Seat seat2 = Seat.create(seatId2, new EventId(eventId), "A2");
                seat1.lockFor(reservationId, new EventId(eventId));
                seat2.lockFor(reservationId, new EventId(eventId));

                CancelReservationCommand command = new CancelReservationCommand(reservationId.value(), userId);

                when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
                when(seatRepository.findAllById(seatIds)).thenReturn(Set.of(seat1, seat2));

                handler.handle(command);

                ArgumentCaptor<Reservation> reservationCaptor = ArgumentCaptor.forClass(Reservation.class);
                verify(reservationRepository, times(1)).save(reservationCaptor.capture());
                assertThat(reservationCaptor.getValue().getStatus()).isEqualTo(ReservationStatus.CANCELLED);

                verify(seatRepository, times(1)).saveAll(Set.of(seat1, seat2));
                assertThat(seat1.getStatus()).isEqualTo(SeatStatus.AVAILABLE);
                assertThat(seat2.getStatus()).isEqualTo(SeatStatus.AVAILABLE);
                assertThat(seat1.getLockedByReservationId()).isNull();
        }

        @Test
        public void shouldCancelConfirmedReservationAndReleaseSoldSeats() {
                UserId userId = new UserId(UUID.randomUUID());
                UUID eventId = UUID.randomUUID();
                SeatId seatId = new SeatId(UUID.randomUUID());

                Reservation reservation = Reservation.create(userId, new EventId(eventId), Set.of(seatId),
                                clock.instant());
                reservation.confirm(userId, clock.instant());
                ReservationId reservationId = reservation.getReservationId();

                Seat seat = Seat.create(seatId, new EventId(eventId), "A1");
                seat.lockFor(reservationId, new EventId(eventId));
                seat.sold(reservationId);

                CancelReservationCommand command = new CancelReservationCommand(reservationId.value(), userId.value());

                when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
                when(seatRepository.findAllById(Set.of(seatId))).thenReturn(Set.of(seat));

                handler.handle(command);

                assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
                assertThat(seat.getStatus()).isEqualTo(SeatStatus.AVAILABLE);
                verify(seatRepository, times(1)).saveAll(Set.of(seat));
                verify(reservationRepository, times(1)).save(reservation);
        }

        @Test
        public void shouldThrowExceptionWhenReservationNotFound() {
                UUID randomReservationId = UUID.randomUUID();
                CancelReservationCommand command = new CancelReservationCommand(randomReservationId, UUID.randomUUID());

                when(reservationRepository.findById(new ReservationId(randomReservationId)))
                                .thenReturn(Optional.empty());

                assertThatThrownBy(() -> handler.handle(command))
                                .isInstanceOf(ReservationNotFoundException.class)
                                .hasMessage("reservation " + randomReservationId + " not found");

                verify(seatRepository, never()).saveAll(any());
                verify(reservationRepository, never()).save(any());
        }

        @Test
        public void shouldThrowExceptionWhenUserIsNotOwner() {
                UserId ownerId = new UserId(UUID.randomUUID());
                UserId hackerId = new UserId(UUID.randomUUID());
                SeatId seatId = new SeatId(UUID.randomUUID());

                Reservation reservation = Reservation.create(ownerId, new EventId(UUID.randomUUID()), Set.of(seatId),
                                clock.instant());
                ReservationId reservationId = reservation.getReservationId();

                CancelReservationCommand command = new CancelReservationCommand(reservationId.value(),
                                hackerId.value());

                when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));

                assertThatThrownBy(() -> handler.handle(command))
                                .isInstanceOf(ReservationOwnershipException.class);

                verify(seatRepository, never()).findAllById(any());
                verify(seatRepository, never()).saveAll(any());
                verify(reservationRepository, never()).save(any());
        }

        @Test
        public void shouldDoNothingWhenReservationIsAlreadyCancelled() {
                UserId userId = new UserId(UUID.randomUUID());
                SeatId seatId = new SeatId(UUID.randomUUID());

                Reservation reservation = Reservation.create(userId, new EventId(UUID.randomUUID()), Set.of(seatId),
                                clock.instant());
                reservation.cancel(userId);

                ReservationId reservationId = reservation.getReservationId();
                CancelReservationCommand command = new CancelReservationCommand(reservationId.value(), userId.value());

                Seat seat = Seat.create(seatId, new EventId(UUID.randomUUID()), "A1");

                when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
                when(seatRepository.findAllById(Set.of(seatId))).thenReturn(Set.of(seat));

                handler.handle(command);

                assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CANCELLED);

                verify(seatRepository, times(1)).saveAll(Set.of(seat));
                verify(reservationRepository, times(1)).save(reservation);
        }

        @Test
        public void shouldThrowExceptionWhenSeatIsLockedByDifferentReservation() {
                UserId userId = new UserId(UUID.randomUUID());
                SeatId seatId = new SeatId(UUID.randomUUID());

                Reservation reservation = Reservation.create(userId, new EventId(UUID.randomUUID()), Set.of(seatId),
                                clock.instant());
                ReservationId reservationId = reservation.getReservationId();

                ReservationId differentReservationId = new ReservationId(UUID.randomUUID());
                EventId eventId = new EventId(UUID.randomUUID());
                Seat corruptedSeat = Seat.create(seatId, eventId, "A1");
                corruptedSeat.lockFor(differentReservationId, eventId);

                CancelReservationCommand command = new CancelReservationCommand(reservationId.value(), userId.value());

                when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
                when(seatRepository.findAllById(Set.of(seatId))).thenReturn(Set.of(corruptedSeat));

                assertThatThrownBy(() -> handler.handle(command))
                                .isInstanceOf(SeatStatusException.class)
                                .hasMessage("cannot release a seat locked by a different reservation");

                verify(seatRepository, never()).saveAll(any());
                verify(reservationRepository, never()).save(any());
        }

        @Test
        public void shouldThrowExceptionWhenCancellingExpiredReservation() {
                UserId userId = new UserId(UUID.randomUUID());
                SeatId seatId = new SeatId(UUID.randomUUID());

                Reservation reservation = Reservation.create(userId, new EventId(UUID.randomUUID()), Set.of(seatId),
                                clock.instant().minus(30, ChronoUnit.MINUTES));

                reservation.expire(clock.instant());

                ReservationId reservationId = reservation.getReservationId();
                CancelReservationCommand command = new CancelReservationCommand(reservationId.value(), userId.value());

                when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));

                assertThatThrownBy(() -> handler.handle(command))
                                .isInstanceOf(ReservationStatusException.class)
                                .hasMessage("cannot cancel expired reservation");

                verify(seatRepository, never()).findAllById(any());
                verify(seatRepository, never()).saveAll(any());
                verify(reservationRepository, never()).save(any());
        }
}