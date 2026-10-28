package com.portfolio.ticketing.booking_engine.domain;

import com.portfolio.ticketing.booking_engine.domain.reservation.Reservation;
import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationId;
import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationStatus;
import com.portfolio.ticketing.booking_engine.domain.reservation.exception.InvalidReservationStatusTransitionException;
import com.portfolio.ticketing.booking_engine.domain.reservation.exception.ReservationExpiredException;
import com.portfolio.ticketing.booking_engine.domain.reservation.exception.ReservationOwnershipException;
import com.portfolio.ticketing.booking_engine.domain.reservation.exception.ReservationValidationException;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatId;
import com.portfolio.ticketing.booking_engine.domain.shared.EventId;
import com.portfolio.ticketing.booking_engine.domain.shared.UserId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class ReservationTest {

    @Test
    void shouldCreateReservationSuccessfully() {
        Instant now = Instant.now();
        UserId userId = new UserId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        Set<SeatId> seats = Set.of(new SeatId(UUID.randomUUID()), new SeatId(UUID.randomUUID()));

        Reservation reservation = Reservation.create(userId, eventId, seats, now);

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.PENDING_PAYMENT);
        assertThat(reservation.getExpiredAt()).isEqualTo(now.plus(15, ChronoUnit.MINUTES));
    }

    @Test
    void shouldConfirmReservationIfPaidOntime() {
        Instant creationTime = Instant.now();
        UserId userId = new UserId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        Set<SeatId> seats = Set.of(new SeatId(UUID.randomUUID()));

        Reservation reservation = Reservation.create(userId, eventId, seats, creationTime);

        Instant paymentTime = creationTime.plus(10, ChronoUnit.MINUTES);
        reservation.confirm(userId, paymentTime);

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);
    }

    @Test
    void shouldThrowExceptionWhenPaymentIsTooLate() {
        Instant creationTime = Instant.now();
        UserId userId = new UserId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        Set<SeatId> seats = Set.of(new SeatId(UUID.randomUUID()));

        Reservation reservation = Reservation.create(userId, eventId, seats, creationTime);
        ReservationId reservationId = reservation.getReservationId();

        Instant paymentTime = creationTime.plus(20, ChronoUnit.MINUTES);

        assertThatThrownBy(() -> reservation.confirm(userId, paymentTime))
                .isInstanceOf(ReservationExpiredException.class)
                .hasMessage("reservation with id " + reservationId.value() + " expired");
    }

    @Test
    void shouldThrowReservationOwnershipException() {
        Instant creationTime = Instant.now();
        UserId userId = new UserId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        Set<SeatId> seats = Set.of(new SeatId(UUID.randomUUID()));

        Reservation reservation = Reservation.create(userId, eventId, seats, creationTime);
        ReservationId reservationId = reservation.getReservationId();
        UserId randomUserId = new UserId(UUID.randomUUID());

        Instant paymentTime = creationTime.plus(10, ChronoUnit.MINUTES);

        assertThatThrownBy(() -> reservation.confirm(randomUserId, paymentTime))
                .isInstanceOf(ReservationOwnershipException.class)
                .hasMessage(
                        "action is forbidden - you don't have permission to modify this resource");
    }

    @Test
    void shouldKeepOldStatusWhenExpireActionIsNotNeeded() {
        Instant creationTime = Instant.now();
        UserId userId = new UserId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        Set<SeatId> seats = Set.of(new SeatId(UUID.randomUUID()));

        Reservation reservation = Reservation.create(userId, eventId, seats, creationTime);
        ReservationStatus oldStatus = reservation.getStatus();

        Instant testingTime = creationTime.plus(5, ChronoUnit.MINUTES);
        reservation.expire(testingTime);

        assertThat(reservation.getStatus()).isEqualTo(oldStatus);
    }

    @Test
    void shouldKeepConfirmedStatusAfterExpireAction() {
        Instant creationTime = Instant.now();
        UserId userId = new UserId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        Set<SeatId> seats = Set.of(new SeatId(UUID.randomUUID()));

        Reservation reservation = Reservation.create(userId, eventId, seats, creationTime);
        Instant confirmTime = creationTime.plus(5, ChronoUnit.MINUTES);
        reservation.confirm(userId, confirmTime);
        ReservationStatus oldStatus = reservation.getStatus();

        Instant testingTime = creationTime.plus(20, ChronoUnit.MINUTES);
        reservation.expire(testingTime);

        assertThat(reservation.getStatus()).isEqualTo(oldStatus);
    }

    @Test
    void shouldExpireReservation() {
        Instant creationTime = Instant.now();
        UserId userId = new UserId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        Set<SeatId> seats = Set.of(new SeatId(UUID.randomUUID()));

        Reservation reservation = Reservation.create(userId, eventId, seats, creationTime);

        Instant testingTime = creationTime.plus(20, ChronoUnit.MINUTES);
        reservation.expire(testingTime);

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.EXPIRED);
    }

    @Test
    void shouldThrowExceptionWhenCancellingSomeoneElsesReservation() {
        Instant creationTime = Instant.now();
        UserId userId = new UserId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        Set<SeatId> seats = Set.of(new SeatId(UUID.randomUUID()));

        Reservation reservation = Reservation.create(userId, eventId, seats, creationTime);
        ReservationId reservationId = reservation.getReservationId();
        UserId randomUserId = new UserId(UUID.randomUUID());

        assertThatThrownBy(() -> reservation.cancel(randomUserId))
                .isInstanceOf(ReservationOwnershipException.class)
                .hasMessage(
                        "action is forbidden - you don't have permission to modify this resource");
    }

    @Test
    void shouldCancelReservationWhenStatusIsPaymentPending() {
        Instant creationTime = Instant.now();
        UserId userId = new UserId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        Set<SeatId> seats = Set.of(new SeatId(UUID.randomUUID()));

        Reservation reservation = Reservation.create(userId, eventId, seats, creationTime);
        reservation.cancel(userId);

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
    }

    @Test
    void shouldCancelReservationWhenStatusIsConfirmed() {
        Instant creationTime = Instant.now();
        UserId userId = new UserId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        Set<SeatId> seats = Set.of(new SeatId(UUID.randomUUID()));

        Reservation reservation = Reservation.create(userId, eventId, seats, creationTime);
        reservation.confirm(userId, creationTime);

        reservation.cancel(userId);

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
    }

    @Test
    void shouldThrowExceptionWhenCancellingExpiredReservation() {
        Instant creationTime = Instant.now();
        UserId userId = new UserId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        Set<SeatId> seats = Set.of(new SeatId(UUID.randomUUID()));

        Reservation reservation = Reservation.create(userId, eventId, seats, creationTime);
        Instant expiredTime = creationTime.plus(30, ChronoUnit.MINUTES);
        reservation.expire(expiredTime);

        assertThatThrownBy(() -> reservation.cancel(userId))
                .isInstanceOf(InvalidReservationStatusTransitionException.class)
                .hasMessage(String.format("cannot change reservation status from %s to %s", reservation.getStatus(), ReservationStatus.CANCELLED));

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.EXPIRED);
    }

    @Test
    void shouldDoNothingWhenCancellingAlreadyCancelledReservation() {
        Instant creationTime = Instant.now();
        UserId userId = new UserId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        Set<SeatId> seats = Set.of(new SeatId(UUID.randomUUID()));

        Reservation reservation = Reservation.create(userId, eventId, seats, creationTime);

        reservation.cancel(userId);
        reservation.cancel(userId);

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
    }

    @Test
    void shouldThrowExceptionWhenCreatingReservationWithNullSeats() {
        Instant now = Instant.now();
        UserId userId = new UserId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());

        assertThatThrownBy(() -> Reservation.create(userId, eventId, null, now))
                .isInstanceOf(ReservationValidationException.class)
                .hasMessage("reservation must have at least one seat");
    }

    @Test
    void shouldThrowExceptionWhenCreatingReservationWithEmptySeats() {
        Instant now = Instant.now();
        UserId userId = new UserId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());

        assertThatThrownBy(() -> Reservation.create(userId, eventId, Set.of(), now))
                .isInstanceOf(ReservationValidationException.class)
                .hasMessage("reservation must have at least one seat");
    }

    @Test
    void shouldThrowExceptionWhenConfirmingCancelledReservation() {
        Instant creationTime = Instant.now();
        UserId userId = new UserId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        Set<SeatId> seats = Set.of(new SeatId(UUID.randomUUID()));

        Reservation reservation = Reservation.create(userId, eventId, seats, creationTime);

        reservation.cancel(userId);

        Instant paymentTime = creationTime.plus(5, ChronoUnit.MINUTES);

        assertThatThrownBy(() -> reservation.confirm(userId, paymentTime))
                .isInstanceOf(InvalidReservationStatusTransitionException.class)
                .hasMessage(String.format("cannot change reservation status from %s to %s", reservation.getStatus(), ReservationStatus.CONFIRMED));
    }
}