package com.portfolio.ticketing.booking_engine.infrastructure.persistence; // Dostosuj paczkę!

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.portfolio.ticketing.booking_engine.application.query.dto.ReservationDetailsResponse;
import com.portfolio.ticketing.booking_engine.domain.EventSeatStatus;
import com.portfolio.ticketing.booking_engine.domain.ReservationStatus;
import com.portfolio.ticketing.booking_engine.domain.exception.EventSeatNotFoundException;
import com.portfolio.ticketing.booking_engine.domain.exception.ReservationNotFoundException;
import com.portfolio.ticketing.booking_engine.domain.exception.ReservationOwnershipException;

@ExtendWith(MockitoExtension.class)
class JpaReservationQueryServiceTest {

    @Mock
    private SpringDataReservationRepository reservationRepository;

    @Mock
    private SpringDataEventSeatRepository seatRepository;

    @InjectMocks
    private JpaReservationQueryService queryService;

    @Test
    void shouldReturnReservationDetailsWhenAllConditionsMet() {
        // given
        String reservationId = UUID.randomUUID().toString();
        String userId = "user-123";
        String eventId = UUID.randomUUID().toString();
        List<String> seatIds = List.of("seat-1", "seat-2");

        ReservationEntity reservation = new ReservationEntity(reservationId, userId, eventId, seatIds,
                Instant.now().plusSeconds(900), ReservationStatus.PENDING_PAYMENT, null);

        EventSeatEntity seat1 = new EventSeatEntity("seat-1", eventId, "A1", EventSeatStatus.LOCKED, reservationId,
                null);
        EventSeatEntity seat2 = new EventSeatEntity("seat-2", eventId, "A2", EventSeatStatus.LOCKED, reservationId,
                null);

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
        when(seatRepository.findAllById(seatIds)).thenReturn(List.of(seat1, seat2));

        // when
        ReservationDetailsResponse result = queryService.getReservationDetails(reservationId, userId);

        // then
        assertThat(result.reservationId()).isEqualTo(reservationId);
        assertThat(result.seats()).hasSize(2);
        assertThat(result.seats().get(0).seatNumber()).isEqualTo("A1");
    }

    @Test
    void shouldThrowWhenReservationNotFound() {
        String reservationId = "unknown";
        when(reservationRepository.findById(reservationId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> queryService.getReservationDetails(reservationId, "user-123"))
                .isInstanceOf(ReservationNotFoundException.class);
    }

    @Test
    void shouldThrowWhenUserIsNotOwner() {
        String reservationId = "res-1";
        var reservation = new ReservationEntity(reservationId, "owner-user", "event-1", List.of(),
                Instant.now(), ReservationStatus.PENDING_PAYMENT, null);

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));

        assertThatThrownBy(() -> queryService.getReservationDetails(reservationId, "hacker-user"))
                .isInstanceOf(ReservationOwnershipException.class);
    }

    @Test
    void shouldThrowWhenSomeSeatsAreMissingInDatabase() {
        String reservationId = "res-1";
        String userId = "user-123";
        List<String> expectedSeatIds = List.of("seat-1", "seat-2");

        var reservation = new ReservationEntity(reservationId, userId, "event-1", expectedSeatIds,
                Instant.now(), ReservationStatus.PENDING_PAYMENT, 0L);
        var onlyOneSeatFound = new EventSeatEntity("seat-1", "event-1", "A1", EventSeatStatus.LOCKED, reservationId,
                null);

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));

        when(seatRepository.findAllById(expectedSeatIds)).thenReturn(List.of(onlyOneSeatFound));

        assertThatThrownBy(() -> queryService.getReservationDetails(reservationId, userId))
                .isInstanceOf(EventSeatNotFoundException.class);
    }
}