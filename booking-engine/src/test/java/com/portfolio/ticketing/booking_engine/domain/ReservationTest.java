package com.portfolio.ticketing.booking_engine.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.portfolio.ticketing.booking_engine.domain.exception.ReservationExpiredException;
import com.portfolio.ticketing.booking_engine.domain.exception.ReservationOwnershipException;
import com.portfolio.ticketing.booking_engine.domain.exception.ReservationStatusException;

public class ReservationTest {

    @Test
    void shouldCreateReservationSuccessfully() {
        Instant now = Instant.now();
        Set<String> seats = Set.of("A1", "A2", "A3");
        Reservation reservation = Reservation.create("user-id-1", "event-id-1", seats, now);

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.PENDING_PAYMENT);
        assertThat(reservation.getExpiredAt()).isEqualTo(now.plus(15, ChronoUnit.MINUTES));
    }

    @Test
    void shouldConfirmReservationIfPaidOntime() {
        Instant creationTime = Instant.now();

        Set<String> seats = Set.of("A1", "A2", "A3");
        String userId = "user-id-1";
        Reservation reservation = Reservation.create(userId, "event-id-1", seats, creationTime);

        Instant paymentTime = creationTime.plus(10, ChronoUnit.MINUTES);
        reservation.confirm(userId, paymentTime);

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);
    }

    @Test
    void shouldThrowExceptionWhenPaymentIsTooLate() {
        Instant creationTime = Instant.now();

        Set<String> seats = Set.of("A1", "A2", "A3");
        String userId = "user-id-1";
        Reservation reservation = Reservation.create(userId, "event-id-1", seats, creationTime);
        String reservationId = reservation.getReservationId();

        Instant paymentTime = creationTime.plus(20, ChronoUnit.MINUTES);

        assertThatThrownBy(() -> reservation.confirm(userId, paymentTime))
                .isInstanceOf(ReservationExpiredException.class)
                .hasMessage("reservation " + reservationId + " expired");
    }

    @Test
    void shouldThrowReservationOwnershipException() {
        Instant creationTime = Instant.now();

        Set<String> seats = Set.of("A1", "A2", "A3");
        String userId = "user-id-1";
        Reservation reservation = Reservation.create(userId, "event-id-1", seats, creationTime);
        String reservationId = reservation.getReservationId();
        String randomUserId = UUID.randomUUID().toString();

        Instant paymentTime = creationTime.plus(10, ChronoUnit.MINUTES);

        assertThatThrownBy(() -> reservation.confirm(randomUserId, paymentTime))
                .isInstanceOf(ReservationOwnershipException.class)
                .hasMessage("user " + randomUserId + " is not the owner of reservation " + reservationId);
    }

    @Test
    void shouldKeepOldStatusWhenExpireActionIsNotNeeded() {
        // given
        Instant creationTime = Instant.now();
        Set<String> seats = Set.of("A1", "A2", "A3");
        String userId = "user-id-1";
        Reservation reservation = Reservation.create(userId, "event-id-1", seats, creationTime);
        ReservationStatus oldStatus = reservation.getStatus();

        Instant testingTime = creationTime.plus(5, ChronoUnit.MINUTES);

        // when
        reservation.expire(testingTime);

        // then
        assertThat(reservation.getStatus()).isEqualTo(oldStatus);
    }

    @Test
    void shouldKeepConfirmedStatusAfterExpireAction() {
        // given
        Instant creationTime = Instant.now();
        Set<String> seats = Set.of("A1", "A2", "A3");
        String userId = "user-id-1";
        Reservation reservation = Reservation.create(userId, "event-id-1", seats, creationTime);
        Instant confirmTime = creationTime.plus(5, ChronoUnit.MINUTES);
        reservation.confirm(userId, confirmTime);
        ReservationStatus oldStatus = reservation.getStatus();

        Instant testingTime = creationTime.plus(20, ChronoUnit.MINUTES);

        // when
        reservation.expire(testingTime);

        // then
        assertThat(reservation.getStatus()).isEqualTo(oldStatus);
    }

    @Test
    void shouldExpireReservation() {
        // given
        Instant creationTime = Instant.now();
        Set<String> seats = Set.of("A1", "A2", "A3");
        String userId = "user-id-1";
        Reservation reservation = Reservation.create(userId, "event-id-1", seats, creationTime);

        Instant testingTime = creationTime.plus(20, ChronoUnit.MINUTES);

        // when
        reservation.expire(testingTime);

        // then
        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.EXPIRED);
    }

    @Test
    void shouldThrowExceptionWhenCancellingSomeoneElsesReservation() {
        // given
        Instant creationTime = Instant.now();

        Set<String> seats = Set.of("A1", "A2", "A3");
        String userId = "user-id-1";
        Reservation reservation = Reservation.create(userId, "event-id-1", seats, creationTime);
        String reservationId = reservation.getReservationId();
        String randomUserId = UUID.randomUUID().toString();

        // when & then
        assertThatThrownBy(() -> reservation.cancel(randomUserId)).isInstanceOf(ReservationOwnershipException.class)
                .hasMessage("user " + randomUserId + " is not the owner of reservation " + reservationId);
    }

    @Test
    void shouldCancelReservationWhenStatusIsPaymentPending() {
        // given
        Instant creationTime = Instant.now();

        Set<String> seats = Set.of("A1", "A2", "A3");
        String userId = "user-id-1";
        Reservation reservation = Reservation.create(userId, "event-id-1", seats, creationTime);

        // when
        reservation.cancel(userId);

        // then
        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
    }

    @Test
    void shouldCancelReservationWhenStatusIsConfirmed() {
        // given
        Instant creationTime = Instant.now();

        Set<String> seats = Set.of("A1", "A2", "A3");
        String userId = "user-id-1";
        Reservation reservation = Reservation.create(userId, "event-id-1", seats, creationTime);
        reservation.confirm(userId, creationTime);

        // when
        reservation.cancel(userId);

        // then
        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
    }

    @Test
    void shouldThrowExceptionWhenCancellingExpiredReservation() {
        // given
        Instant creationTime = Instant.now();

        Set<String> seats = Set.of("A1", "A2", "A3");
        String userId = "user-id-1";
        Reservation reservation = Reservation.create(userId, "event-id-1", seats, creationTime);
        Instant expiredTime = creationTime.plus(30, ChronoUnit.MINUTES);
        reservation.expire(expiredTime);

        // when
        assertThatThrownBy(() -> reservation.cancel(userId)).isInstanceOf(ReservationStatusException.class)
                .hasMessage("cannot cancel expired reservation");

        // then
        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.EXPIRED);
    }

    @Test
    void shouldDoNothingWhenCancellingAlreadyCancelledReservation() {
        // given
        Instant creationTime = Instant.now();
        Set<String> seats = Set.of("A1", "A2", "A3");
        String userId = "user-id-1";
        Reservation reservation = Reservation.create(userId, "event-id-1", seats, creationTime);

        reservation.cancel(userId);

        // when
        reservation.cancel(userId);

        // then
        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
    }
}
