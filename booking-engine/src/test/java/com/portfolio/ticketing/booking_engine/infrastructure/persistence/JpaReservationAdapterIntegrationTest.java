package com.portfolio.ticketing.booking_engine.infrastructure.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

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

import com.portfolio.ticketing.booking_engine.domain.Reservation;
import com.portfolio.ticketing.booking_engine.domain.ReservationStatus;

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
        // Given
        Reservation reservation = Reservation.restore(
                "res-100", "user-1", "event-1", List.of("seat-1", "seat-2"),
                Instant.now().plusSeconds(600), ReservationStatus.PENDING_PAYMENT, null);

        // When
        adapter.save(reservation);
        Optional<Reservation> fetched = adapter.findById("res-100");

        // Then
        assertThat(fetched).isPresent();
        assertThat(fetched.get().getReservationId()).isEqualTo("res-100");
        assertThat(fetched.get().getEventSeatIds()).containsExactlyInAnyOrder("seat-1", "seat-2");
        assertThat(fetched.get().getVersion()).isZero();
    }

    @Test
    void shouldThrowExceptionOnConcurrentModification_OptimisticLocking() {
        Reservation initialReservation = Reservation.restore(
                "res-200", "user-1", "event-1", List.of("seat-1"),
                Instant.now().plusSeconds(600), ReservationStatus.PENDING_PAYMENT, null);
        adapter.save(initialReservation);

        Reservation user1View = adapter.findById("res-200").orElseThrow();
        Reservation user2View = adapter.findById("res-200").orElseThrow();

        Reservation modifiedByUser1 = Reservation.restore(
                user1View.getReservationId(), user1View.getUserId(), user1View.getEventId(),
                user1View.getEventSeatIds(), user1View.getExpiredAt(),
                ReservationStatus.CONFIRMED,
                user1View.getVersion());
        adapter.save(modifiedByUser1);

        Reservation modifiedByUser2 = Reservation.restore(
                user2View.getReservationId(), user2View.getUserId(), user2View.getEventId(),
                user2View.getEventSeatIds(), user2View.getExpiredAt(),
                ReservationStatus.CANCELLED,
                user2View.getVersion());

        assertThrows(ObjectOptimisticLockingFailureException.class, () -> {
            adapter.save(modifiedByUser2);
        });
    }
}
