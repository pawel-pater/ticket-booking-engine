package com.portfolio.ticketing.booking_engine.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.portfolio.ticketing.booking_engine.domain.exception.ReservationExpiredException;
import com.portfolio.ticketing.booking_engine.domain.exception.ReservationOwnershipException;

public class ReservationTest {

    @Test
    void shouldCreateReservationSuccessfully() {
        Instant now = Instant.now();
        List<String> seats = List.of("A1", "A2", "A3");
        Reservation reservation = Reservation.create("user-id-1", "event-id-1", seats, now);

        assertThat(reservation.getStatus().equals(ReservationStatus.PENDING_PAYMENT));
        assertThat(reservation.getExpiredAt().equals(now.plus(15, ChronoUnit.MINUTES)));
    }

    @Test
    void shouldConfirmReservationIfPaidOntime() {
        Instant creationTime = Instant.now();

        List<String> seats = List.of("A1", "A2", "A3");
        String userId = "user-id-1";
        Reservation reservation = Reservation.create(userId, "event-id-1", seats, creationTime);

        Instant paymentTime = creationTime.plus(10, ChronoUnit.MINUTES);
        reservation.confirm(userId, paymentTime);

        assertThat(reservation.getStatus().equals(ReservationStatus.CONFIRMED));
    }

    @Test
    void shouldThrowExceptionWhenPaymentIsTooLate() {
        Instant creationTime = Instant.now();

        List<String> seats = List.of("A1", "A2", "A3");
        String userId = "user-id-1";
        Reservation reservation = Reservation.create(userId, "event-id-1", seats, creationTime);
        String reservationId = reservation.getReservationId();

        Instant paymentTime = creationTime.plus(20, ChronoUnit.MINUTES);

        assertThatThrownBy(() -> reservation.confirm(userId, paymentTime)).isInstanceOf(ReservationExpiredException.class)
                .hasMessage("reservation " + reservationId + " expired");
    }

    @Test
    void shouldThrowReservationOwnershipException() {
        Instant creationTime = Instant.now();

        List<String> seats = List.of("A1", "A2", "A3");
        String userId = "user-id-1";
        Reservation reservation = Reservation.create(userId, "event-id-1", seats, creationTime);
        String reservationId = reservation.getReservationId();
        String randomUserId = UUID.randomUUID().toString();

        Instant paymentTime = creationTime.plus(10, ChronoUnit.MINUTES);

        assertThatThrownBy(() -> reservation.confirm(randomUserId, paymentTime)).isInstanceOf(ReservationOwnershipException.class)
                .hasMessage("user " + randomUserId + " is not the owner of reservation " + reservationId);
    }
}
