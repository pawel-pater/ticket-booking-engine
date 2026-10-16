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

import org.junit.Test;
import org.mockito.ArgumentCaptor;

import com.portfolio.ticketing.TestClock;
import com.portfolio.ticketing.booking_engine.application.command.dto.ExpireReservationCommand;
import com.portfolio.ticketing.booking_engine.domain.reservation.Reservation;
import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationId;
import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationRepository;
import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationStatus;
import com.portfolio.ticketing.booking_engine.domain.reservation.exception.ReservationNotFoundException;
import com.portfolio.ticketing.booking_engine.domain.seat.Seat;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatId;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatRepository;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatStatus;
import com.portfolio.ticketing.booking_engine.domain.seat.exception.SeatStatusException;
import com.portfolio.ticketing.booking_engine.domain.shared.EventId;
import com.portfolio.ticketing.booking_engine.domain.shared.UserId;

public class ExpireReservationCommandHandlerTest {
    private final ReservationRepository reservationRepository = mock(ReservationRepository.class);
    private final SeatRepository seatRepository = mock(SeatRepository.class);
    private final TestClock clock = new TestClock();

    private final ExpireReservationCommandHandler handler = new ExpireReservationCommandHandler(
            reservationRepository, seatRepository, clock);

    @Test
    public void shouldExpireReservationAndUnlockSeats() {
        UUID userId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();

        Seat seat1 = Seat.create(new SeatId(UUID.randomUUID()), new EventId(eventId), "A1");
        Seat seat2 = Seat.create(new SeatId(UUID.randomUUID()), new EventId(eventId), "A2");
        Set<SeatId> seatIds = Set.of(seat1.getSeatId(), seat2.getSeatId());

        Instant creationTime = clock.instant().minus(20, ChronoUnit.MINUTES);

        Reservation reservation = Reservation.create(new UserId(userId), new EventId(eventId), seatIds, creationTime);

        ReservationId reservationId = reservation.getReservationId();

        seat1.lockFor(reservationId, new EventId(eventId));
        seat2.lockFor(reservationId, new EventId(eventId));

        Instant expiredTime = clock.instant();
        ExpireReservationCommand command = new ExpireReservationCommand(reservationId.value());

        clock.setTime(expiredTime);

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
        when(seatRepository.findAllById(seatIds)).thenReturn(Set.of(seat1, seat2));

        ArgumentCaptor<Reservation> captor = ArgumentCaptor.forClass(Reservation.class);

        handler.handle(command);

        verify(reservationRepository, times(1)).save(captor.capture());
        Reservation capturedReservation = captor.getValue();
        assertThat(capturedReservation.getStatus()).isEqualTo(ReservationStatus.EXPIRED);
        verify(seatRepository, times(1)).saveAll(Set.of(seat1, seat2));

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.EXPIRED);
        assertThat(seat1.getStatus()).isEqualTo(SeatStatus.AVAILABLE);
    }

    @Test
    public void shouldThrowExceptionWhenReservationNotFound() {
        UUID randomReservationId = UUID.randomUUID();

        when(reservationRepository.findById(new ReservationId(randomReservationId))).thenReturn(Optional.empty());

        ExpireReservationCommand command = new ExpireReservationCommand(randomReservationId);

        assertThatThrownBy(() -> handler.handle(command)).isInstanceOf(ReservationNotFoundException.class)
                .hasMessage("reservation " + randomReservationId + " not found");
    }

    @Test
    public void shouldThrowSeatStatusExceptionWhenSeatIsAlreadySold() {
        UUID userId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();

        Seat seat = Seat.create(new SeatId(UUID.randomUUID()), new EventId(eventId), "A1");
        Seat seat2 = Seat.create(new SeatId(UUID.randomUUID()), new EventId(eventId), "A2");
        Set<SeatId> seatIds = Set.of(seat.getSeatId(), seat2.getSeatId());

        Instant pastTime = clock.instant().minus(20, ChronoUnit.MINUTES);

        Reservation reservation = Reservation.create(new UserId(userId), new EventId(eventId), seatIds, pastTime);
        ReservationId reservationId = reservation.getReservationId();

        seat.lockFor(reservationId, new EventId(eventId));
        seat2.lockFor(reservationId, new EventId(eventId));

        seat.sold(reservationId);
        seat2.sold(reservationId);

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
        when(seatRepository.findAllById(seatIds)).thenReturn(Set.of(seat, seat2));

        ExpireReservationCommand command = new ExpireReservationCommand(reservationId.value());

        assertThatThrownBy(() -> handler.handle(command)).isInstanceOf(SeatStatusException.class)
                .hasMessage("cannot unlock a sold event seat");

    }

    @Test
    public void shouldNotExpireIfReservationIsAlreadyConfirmed() {
        UUID userId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        SeatId seatId = new SeatId(UUID.randomUUID());

        Reservation reservation = Reservation.create(new UserId(userId), new EventId(eventId), Set.of(seatId),
                clock.instant());

        reservation.confirm(new UserId(userId), clock.instant());

        ReservationId reservationId = reservation.getReservationId();

        ExpireReservationCommand command = new ExpireReservationCommand(reservationId.value());

        clock.setTime(clock.instant().plus(30, ChronoUnit.MINUTES));

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));

        handler.handle(command);

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);

        verify(seatRepository, never()).findAllById(any());
        verify(seatRepository, never()).saveAll(any());
        verify(reservationRepository, never()).save(any());
    }

    @Test
    public void shouldNotExpireIfTimeHasNotElapsed() {
        UUID userId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        SeatId seatId = new SeatId(UUID.randomUUID());

        Instant creationTime = clock.instant();
        Reservation reservation = Reservation.create(new UserId(userId), new EventId(eventId), Set.of(seatId),
                creationTime);
        ReservationId reservationId = reservation.getReservationId();

        Instant tooEarlyTime = creationTime.plus(5, ChronoUnit.MINUTES);
        ExpireReservationCommand command = new ExpireReservationCommand(reservationId.value());

        clock.setTime(tooEarlyTime);

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));

        handler.handle(command);

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.PENDING_PAYMENT);

        verify(seatRepository, never()).findAllById(any());
        verify(seatRepository, never()).saveAll(any());
        verify(reservationRepository, never()).save(any());
    }

    @Test
    public void shouldDoNothingIfReservationIsAlreadyExpired() {
        UUID userId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        SeatId seatId = new SeatId(UUID.randomUUID());

        Instant pastTime = clock.instant().minus(30, ChronoUnit.MINUTES);
        Reservation reservation = Reservation.create(new UserId(userId), new EventId(eventId), Set.of(seatId),
                pastTime);

        reservation.expire(clock.instant());
        ReservationId reservationId = reservation.getReservationId();

        ExpireReservationCommand command = new ExpireReservationCommand(reservationId.value());

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));

        handler.handle(command);

        verify(seatRepository, never()).findAllById(any());
        verify(seatRepository, never()).saveAll(any());
        verify(reservationRepository, never()).save(any());
    }
}
