package com.portfolio.ticketing.booking_engine.application.command;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.portfolio.ticketing.TestClock;
import com.portfolio.ticketing.booking_engine.application.command.dto.PayReservationCommand;
import com.portfolio.ticketing.booking_engine.domain.reservation.Reservation;
import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationId;
import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationRepository;
import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationStatus;
import com.portfolio.ticketing.booking_engine.domain.reservation.exception.ReservationExpiredException;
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

public class PayReservationCommandHandlerTest {
        private final ReservationRepository reservationRepository = mock(ReservationRepository.class);
        private final SeatRepository seatRepository = mock(SeatRepository.class);
        private final TestClock clock = new TestClock();
        private final PayReservationCommandHandler handler = new PayReservationCommandHandler(reservationRepository,
                        seatRepository, clock);

        @Test
        public void shouldPayReservation() {
                UUID userId = UUID.randomUUID();
                UUID eventId = UUID.randomUUID();
                UUID seatId1 = UUID.randomUUID();
                UUID seatId2 = UUID.randomUUID();

                Seat seat1 = Seat.create(new SeatId(seatId1), new EventId(eventId), "A1");
                Seat seat2 = Seat.create(new SeatId(seatId2), new EventId(eventId), "A2");
                Set<SeatId> seatIds = Set.of(seat1.getSeatId(), seat2.getSeatId());

                Instant createdTime = clock.instant();

                Reservation reservation = Reservation.create(new UserId(userId), new EventId(eventId), seatIds,
                                createdTime);
                ReservationId reservationId = reservation.getReservationId();

                seat1.lockFor(reservationId, new EventId(eventId));
                seat2.lockFor(reservationId, new EventId(eventId));

                when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));

                when(seatRepository.findAllById(seatIds)).thenReturn(Set.of(seat1, seat2));

                ArgumentCaptor<Reservation> captor = ArgumentCaptor.forClass(Reservation.class);

                Instant paymentTime = createdTime.plus(10, ChronoUnit.MINUTES);

                PayReservationCommand command = new PayReservationCommand(reservationId.value(),
                                userId);

                clock.setTime(paymentTime);

                handler.handle(command);

                verify(reservationRepository, times(1)).save(captor.capture());
                Reservation capturedReservation = captor.getValue();
                assertThat(capturedReservation.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);

                verify(seatRepository, times(1)).saveAll(Set.of(seat1, seat2));

                assertThat(seat1.getStatus()).isEqualTo(SeatStatus.SOLD);
                assertThat(seat2.getStatus()).isEqualTo(SeatStatus.SOLD);
        }

        @Test
        public void shouldThrowExceptionWhenReservationSeatIsMissingFromDatabase() {
                UUID userId = UUID.randomUUID();
                UUID eventId = UUID.randomUUID();
                Seat seat = Seat.create(new SeatId(UUID.randomUUID()), new EventId(eventId), "A1");
                SeatId missingSeatId = new SeatId(UUID.randomUUID());
                Set<SeatId> seatIds = Set.of(seat.getSeatId(), missingSeatId);
                Reservation reservation = Reservation.create(new UserId(userId), new EventId(eventId), seatIds,
                                clock.instant());
                ReservationId reservationId = reservation.getReservationId();

                seat.lockFor(reservationId, new EventId(eventId));

                when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
                when(seatRepository.findAllById(seatIds)).thenReturn(Set.of(seat));

                PayReservationCommand command = new PayReservationCommand(reservationId.value(), userId);

                assertThatThrownBy(() -> handler.handle(command))
                                .isInstanceOf(IllegalStateException.class)
                                .hasMessage("some seats are missing from the database");

                verify(seatRepository, never()).saveAll(any());
                verify(reservationRepository, never()).save(any());
        }

        @Test
        public void shouldThrowReservationExpiredException() {
                UUID userId = UUID.randomUUID();
                UUID eventId = UUID.randomUUID();
                UUID seatId1 = UUID.randomUUID();
                UUID seatId2 = UUID.randomUUID();
                Instant createdTime = clock.instant();

                Seat seat1 = Seat.create(new SeatId(seatId1), new EventId(eventId), "A1");
                Seat seat2 = Seat.create(new SeatId(seatId2), new EventId(eventId), "A2");

                Reservation reservation = Reservation.create(new UserId(userId), new EventId(eventId),
                                Set.of(seat1.getSeatId(), seat2.getSeatId()), createdTime);

                ReservationId reservationId = reservation.getReservationId();

                seat1.lockFor(reservationId, new EventId(eventId));
                seat2.lockFor(reservationId, new EventId(eventId));

                when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
                when(seatRepository.findAllById(Set.of(seat1.getSeatId(), seat2.getSeatId())))
                                .thenReturn(Set.of(seat1, seat2));

                Instant delayPayment = createdTime.plus(30, ChronoUnit.MINUTES);

                PayReservationCommand command = new PayReservationCommand(reservationId.value(), userId);

                clock.setTime(delayPayment);

                assertThatThrownBy(() -> handler.handle(command)).isInstanceOf(ReservationExpiredException.class)
                                .hasMessage("reservation " + reservationId.value() + " expired");

                verify(reservationRepository, never()).save(any());
                verify(seatRepository, never()).saveAll(any());
        }

        @Test
        public void shouldThrowReservationOwnershipExceptionWhenPaidByDifferentUser() {
                UUID ownerId = UUID.randomUUID();
                UUID differentUserId = UUID.randomUUID();
                UUID eventId = UUID.randomUUID();

                SeatId seatId1 = new SeatId(UUID.randomUUID());
                Seat seat1 = Seat.create(seatId1, new EventId(eventId), "A1");
                SeatId seatId2 = new SeatId(UUID.randomUUID());
                Seat seat2 = Seat.create(seatId2, new EventId(eventId), "A2");

                Instant createdTime = clock.instant();

                Reservation reservation = Reservation.create(new UserId(ownerId), new EventId(eventId),
                                Set.of(seatId1, seatId2), createdTime);

                ReservationId reservationId = reservation.getReservationId();

                seat1.lockFor(reservationId, new EventId(eventId));
                seat2.lockFor(reservationId, new EventId(eventId));

                when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
                when(seatRepository.findAllById(Set.of(seatId1, seatId2))).thenReturn(Set.of(seat1, seat2));

                Instant paymentTime = createdTime.plus(10, ChronoUnit.MINUTES);

                PayReservationCommand command = new PayReservationCommand(reservationId.value(), differentUserId);

                clock.setTime(paymentTime);

                assertThatThrownBy(() -> handler.handle(command)).isInstanceOf(ReservationOwnershipException.class)
                                .hasMessageContaining(
                                                "user " + differentUserId + " is not the owner of reservation "
                                                                + reservationId.value());
        }

        @Test
        public void shouldThrowExceptionWhenReservationNotFound() {
                UUID userId = UUID.randomUUID();
                UUID randomReservationId = UUID.randomUUID();

                when(reservationRepository.findById(new ReservationId(randomReservationId)))
                                .thenReturn(Optional.empty());

                PayReservationCommand command = new PayReservationCommand(randomReservationId, userId);

                assertThatThrownBy(() -> handler.handle(command)).isInstanceOf(ReservationNotFoundException.class)
                                .hasMessage("reservation " + randomReservationId + " not found");
        }

        @Test
        public void shouldThrowReservationStatusExceptionWhenAlreadyConfirmed() {
                UserId userId = new UserId(UUID.randomUUID());
                EventId eventId = new EventId(UUID.randomUUID());
                SeatId seatId1 = new SeatId(UUID.randomUUID());
                Seat seat1 = Seat.create(seatId1, eventId, "A1");
                SeatId seatId2 = new SeatId(UUID.randomUUID());
                Seat seat2 = Seat.create(seatId2, eventId, "A2");
                Reservation reservation = Reservation.create(userId, eventId,
                                Set.of(seatId1, seatId2), clock.instant());

                reservation.confirm(userId, clock.instant());

                PayReservationCommand command = new PayReservationCommand(
                                reservation.getReservationId().value(),
                                userId.value());

                when(reservationRepository.findById(reservation.getReservationId()))
                                .thenReturn(Optional.of(reservation));
                when(seatRepository.findAllById(reservation.getSeatIds())).thenReturn(Set.of(seat1, seat2));

                assertThatThrownBy(() -> handler.handle(command))
                                .isInstanceOf(ReservationStatusException.class)
                                .hasMessage("only pending reservations can be confirmed");

                verify(seatRepository, never()).saveAll(any());
        }

        @Test
        public void shouldThrowSeatStatusExceptionWhenSeatIsLockedByDifferentReservation() {
                UserId userId = new UserId(UUID.randomUUID());
                SeatId seatId = new SeatId(UUID.randomUUID());

                Reservation reservation = Reservation.create(userId, new EventId(UUID.randomUUID()), Set.of(seatId),
                                clock.instant());

                EventId eventId = new EventId(UUID.randomUUID());
                Seat corruptedSeat = Seat.create(seatId, eventId, "A1");
                corruptedSeat.lockFor(new ReservationId(UUID.randomUUID()), eventId);

                PayReservationCommand command = new PayReservationCommand(reservation.getReservationId().value(),
                                userId.value());

                when(reservationRepository.findById(reservation.getReservationId()))
                                .thenReturn(Optional.of(reservation));
                when(seatRepository.findAllById(Set.of(seatId))).thenReturn(Set.of(corruptedSeat));

                assertThatThrownBy(() -> handler.handle(command))
                                .isInstanceOf(SeatStatusException.class)
                                .hasMessage("seat is locked by a different reservation");
        }

        @Test
        public void shouldThrowSeatStatusExceptionWhenTryingToSellAvailableSeat() {
                UserId userId = new UserId(UUID.randomUUID());
                SeatId seatId = new SeatId(UUID.randomUUID());

                Reservation reservation = Reservation.create(userId, new EventId(UUID.randomUUID()), Set.of(seatId),
                                clock.instant());

                Seat availableSeat = Seat.create(seatId, new EventId(UUID.randomUUID()), "A1");

                PayReservationCommand command = new PayReservationCommand(reservation.getReservationId().value(),
                                userId.value());

                when(reservationRepository.findById(reservation.getReservationId()))
                                .thenReturn(Optional.of(reservation));
                when(seatRepository.findAllById(Set.of(seatId))).thenReturn(Set.of(availableSeat));

                assertThatThrownBy(() -> handler.handle(command))
                                .isInstanceOf(SeatStatusException.class)
                                .hasMessage("cannot sell event seat which is not locked");
        }
}
