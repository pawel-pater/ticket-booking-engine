package com.portfolio.ticketing.booking_engine.infrastructure.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.portfolio.ticketing.booking_engine.domain.reservation.Reservation;
import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationId;
import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationStatus;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatId;
import com.portfolio.ticketing.booking_engine.domain.shared.EventId;
import com.portfolio.ticketing.booking_engine.domain.shared.UserId;

@SpringBootTest
@Testcontainers
class JpaReservationAdapterIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private JpaReservationAdapter adapter;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void shouldSaveAndRestoreReservationCorrectly() {
        ReservationId reservationId = new ReservationId(UUID.randomUUID());
        UserId userId = new UserId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        SeatId seat1 = new SeatId(UUID.randomUUID());
        SeatId seat2 = new SeatId(UUID.randomUUID());

        Reservation reservation = Reservation.restore(
                reservationId,
                userId,
                eventId,
                Set.of(seat1, seat2),
                Instant.now().plusSeconds(600),
                ReservationStatus.PENDING_PAYMENT,
                null);

        adapter.save(reservation);
        Optional<Reservation> fetched = adapter.findById(reservationId);

        assertThat(fetched).isPresent();
        assertThat(fetched.get().getReservationId()).isEqualTo(reservationId);

        assertThat(fetched.get().getSeatIds()).containsExactlyInAnyOrder(seat1, seat2);
        assertThat(fetched.get().getVersion()).isZero();
    }

    @Test
    void shouldThrowExceptionOnConcurrentModification_OptimisticLocking() {
        ReservationId reservationId = new ReservationId(UUID.randomUUID());

        Reservation initialReservation = Reservation.restore(
                reservationId,
                new UserId(UUID.randomUUID()),
                new EventId(UUID.randomUUID()),
                Set.of(new SeatId(UUID.randomUUID())),
                Instant.now().plusSeconds(600),
                ReservationStatus.PENDING_PAYMENT,
                null);
        adapter.save(initialReservation);

        Reservation user1View = adapter.findById(reservationId).orElseThrow();
        Reservation user2View = adapter.findById(reservationId).orElseThrow();

        Reservation modifiedByUser1 = Reservation.restore(
                user1View.getReservationId(),
                user1View.getUserId(),
                user1View.getEventId(),
                user1View.getSeatIds(),
                user1View.getExpiredAt(),
                ReservationStatus.CONFIRMED,
                user1View.getVersion());
        adapter.save(modifiedByUser1);

        Reservation modifiedByUser2 = Reservation.restore(
                user2View.getReservationId(),
                user2View.getUserId(),
                user2View.getEventId(),
                user2View.getSeatIds(),
                user2View.getExpiredAt(),
                ReservationStatus.CANCELLED,
                user2View.getVersion());

        assertThrows(ObjectOptimisticLockingFailureException.class, () -> {
            adapter.save(modifiedByUser2);
        });
    }
}