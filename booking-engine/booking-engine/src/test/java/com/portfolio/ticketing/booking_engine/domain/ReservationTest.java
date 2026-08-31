package com.portfolio.ticketing.booking_engine.domain;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.portfolio.ticketing.booking_engine.domain.exception.ReservationExpiredException;

public class ReservationTest {

    @Test
    void shouldCreateReservationSuccessfully() {
        Instant now = Instant.now();
        List<String> seats = List.of("A1", "A2", "A3");
        Reservation reservation = Reservation.create("user-id-1", "event-id-1", seats, now);

        assert reservation.getStatus().equals(ReservationStatus.PENDING_PAYMENT);
        assert reservation.getExpiredAt().equals(now.plus(15, ChronoUnit.MINUTES));
    }

    @Test
    void shouldConfirmReservationIfPaidOntime() {
        Instant creationTime = Instant.now();

        List<String> seats = List.of("A1", "A2", "A3");
        Reservation reservation = Reservation.create("user-id-1", "event-id-1", seats, creationTime);

        Instant paymentTime = creationTime.plus(10, ChronoUnit.MINUTES);
        reservation.confirm(paymentTime);

        assert reservation.getStatus().equals(ReservationStatus.CONFIRMED);
    }

    @Test
    void shouldThrowExceptionWhenPaymentIsTooLate() {
        Instant creationTime = Instant.now();

        List<String> seats = List.of("A1", "A2", "A3");
        Reservation reservation = Reservation.create("user-id-1", "event-id-1", seats, creationTime);
        String reservationId = reservation.getReservationId();

        Instant paymentTime = creationTime.plus(20, ChronoUnit.MINUTES);

        assertThatThrownBy(() -> reservation.confirm(paymentTime)).isInstanceOf(ReservationExpiredException.class)
                .hasMessage("reservation " + reservationId + " expired");
    }
}
