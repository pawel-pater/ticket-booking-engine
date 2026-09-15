package com.portfolio.ticketing.booking_engine.infrastructure.persistence; // Dostosuj paczkę!

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.portfolio.ticketing.booking_engine.application.query.dto.GetReservationsQuery;
import com.portfolio.ticketing.booking_engine.application.query.dto.PageResponse;
import com.portfolio.ticketing.booking_engine.application.query.dto.ReservationDetailsResponse;
import com.portfolio.ticketing.booking_engine.application.query.dto.ReservationSummaryResponse;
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
        Set<String> seatIds = Set.of("seat-1", "seat-2");

        ReservationEntity reservation = new ReservationEntity(reservationId, userId, eventId, seatIds,
                Instant.now().plusSeconds(900), ReservationStatus.PENDING_PAYMENT, null);

        EventSeatEntity seat1 = new EventSeatEntity("seat-1", eventId, "A1", EventSeatStatus.LOCKED,
                reservationId,
                null);
        EventSeatEntity seat2 = new EventSeatEntity("seat-2", eventId, "A2", EventSeatStatus.LOCKED,
                reservationId,
                null);

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
        when(seatRepository.findAllById(seatIds)).thenReturn(List.of(seat1, seat2));

        // when
        ReservationDetailsResponse result = queryService.getReservationDetails(reservationId, userId);

        // then
        assertThat(result.reservationId()).isEqualTo(reservationId);
        assertThat(result.seats()).hasSize(2);
        assertThat(result.seats())
                .extracting(seat -> seat.seatNumber())
                .containsExactlyInAnyOrder("A1", "A2");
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
        var reservation = new ReservationEntity(reservationId, "owner-user", "event-1", Set.of(),
                Instant.now(), ReservationStatus.PENDING_PAYMENT, null);

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));

        assertThatThrownBy(() -> queryService.getReservationDetails(reservationId, "hacker-user"))
                .isInstanceOf(ReservationOwnershipException.class);
    }

    @Test
    void shouldThrowWhenSomeSeatsAreMissingInDatabase() {
        String reservationId = "res-1";
        String userId = "user-123";
        Set<String> expectedSeatIds = Set.of("seat-1", "seat-2");

        var reservation = new ReservationEntity(reservationId, userId, "event-1", expectedSeatIds,
                Instant.now(), ReservationStatus.PENDING_PAYMENT, 0L);
        var onlyOneSeatFound = new EventSeatEntity("seat-1", "event-1", "A1", EventSeatStatus.LOCKED,
                reservationId,
                null);

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));

        when(seatRepository.findAllById(expectedSeatIds)).thenReturn(List.of(onlyOneSeatFound));

        assertThatThrownBy(() -> queryService.getReservationDetails(reservationId, userId))
                .isInstanceOf(EventSeatNotFoundException.class);
    }

    @Test
    void shouldReturnPaginatedReservations() {
        // given
        String userId = "user-123";
        int page = 0;
        int size = 10;
        Instant dateFrom = Instant.parse("2026-01-01T00:00:00Z");
        Instant dateTo = Instant.parse("2026-12-31T23:59:59Z");

        GetReservationsQuery query = new GetReservationsQuery(userId, page, size, dateFrom, dateTo);

        PageRequest expectedPageRequest = PageRequest.of(page, size,
                Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "createdAt"));

        ReservationEntity entity1 = new ReservationEntity("res-1", userId, "event-1",
                Set.of("seat-1", "seat-2"),
                Instant.now(), ReservationStatus.PENDING_PAYMENT, null);
        ReservationEntity entity2 = new ReservationEntity("res-2", userId, "event-2", Set.of("seat-3"),
                Instant.now(), ReservationStatus.CONFIRMED, null);

        org.springframework.data.domain.Page<ReservationEntity> mockPage = new org.springframework.data.domain.PageImpl<>(
                List.of(entity1, entity2), expectedPageRequest, 2);

        when(reservationRepository.findAllByUserIdAndDateRange(userId, dateFrom, dateTo, expectedPageRequest))
                .thenReturn(mockPage);

        // when
        PageResponse<ReservationSummaryResponse> result = queryService.getReservations(query);

        // then
        assertThat(result.content()).hasSize(2);
        assertThat(result.totalElements()).isEqualTo(2);

        assertThat(result.content().get(0).seatsCount()).isEqualTo(2);
        assertThat(result.content().get(1).seatsCount()).isEqualTo(1);

        assertThat(result.content().get(0).reservationId()).isEqualTo("res-1");
        assertThat(result.content().get(1).reservationStatus()).isEqualTo(ReservationStatus.CONFIRMED);
    }
}