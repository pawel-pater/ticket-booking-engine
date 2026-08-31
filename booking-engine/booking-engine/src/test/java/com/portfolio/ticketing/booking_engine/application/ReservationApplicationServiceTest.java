package com.portfolio.ticketing.booking_engine.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.portfolio.ticketing.booking_engine.domain.EventSeat;
import com.portfolio.ticketing.booking_engine.domain.EventSeatRepository;
import com.portfolio.ticketing.booking_engine.domain.Reservation;
import com.portfolio.ticketing.booking_engine.domain.ReservationRepository;
import com.portfolio.ticketing.booking_engine.domain.exception.EventSeatAlreadyLockedException;

public class ReservationApplicationServiceTest {
    private final ReservationRepository reservationRepository = mock(ReservationRepository.class);
    private final EventSeatRepository eventSeatRepository = mock(EventSeatRepository.class);
    private final ReservationApplicationService service = new ReservationApplicationService(reservationRepository,
            eventSeatRepository);

    @Test
    void shouldCreateAndSaveNewReservation() {
        // given
        String userId = "user-123";
        String eventId = "event-1";
        Instant now = Instant.now();

        EventSeat seat1 = EventSeat.create(eventId, "A-1");
        EventSeat seat2 = EventSeat.create(eventId, "A-2");
        List<String> seatIds = List.of(seat1.getSeatId(), seat2.getSeatId());
        List<EventSeat> seatsFromDatabase = List.of(seat1, seat2);

        // when
        when(eventSeatRepository.findAllById(seatIds)).thenReturn(seatsFromDatabase);
        service.createReservation(userId, eventId, seatIds, now);

        // then
        ArgumentCaptor<Reservation> captor = ArgumentCaptor.forClass(Reservation.class);
        verify(reservationRepository, times(1)).save(captor.capture());

        Reservation savedReservation = captor.getValue();
        assertThat(savedReservation.getUserId()).isEqualTo(userId);
        assertThat(savedReservation.getEventId()).isEqualTo(eventId);
        assertThat(savedReservation.getEventSeatIds()).containsExactlyElementsOf(seatIds);

        verify(eventSeatRepository, times(1)).saveAll(seatsFromDatabase);
    }

    @Test
    void shouldThrowEventSeatAlreadyLockedException() {
        // given
        String userId = "user-123";
        String eventId = "event-1";
        Instant now = Instant.now();

        EventSeat seat1 = EventSeat.create(eventId, "A-1");
        EventSeat seat2 = EventSeat.create(eventId, "A-2");
        List<String> seatIds = List.of(seat1.getSeatId(), seat2.getSeatId());
        List<EventSeat> seatsFromDatabase = List.of(seat1, seat2);

        String previousReservationId = "reservation-id";
        seat2.lockFor(previousReservationId);

        // when
        when(eventSeatRepository.findAllById(seatIds)).thenReturn(seatsFromDatabase);

        assertThatThrownBy(() -> service.createReservation(userId, eventId, seatIds, now))
                .isInstanceOf(EventSeatAlreadyLockedException.class)
                .hasMessage("seat " + seat2.getSeatId() + " is already locked!");

        // then
        ArgumentCaptor<Reservation> captor = ArgumentCaptor.forClass(Reservation.class);
        verify(reservationRepository, times(0)).save(captor.capture());
        verify(eventSeatRepository, times(0)).saveAll(seatsFromDatabase);
    }

    @Test
    void shouldThrowIllegalArgumentException() {
        // given
        String userId = "user-123";
        String eventId = "event-1";
        Instant now = Instant.now();

        String randomId = UUID.randomUUID().toString();
        EventSeat seat1 = EventSeat.create(eventId, "A-1");

        List<String> seatIds = List.of(seat1.getSeatId(), randomId);
        List<EventSeat> seatsFromDatabase = List.of(seat1);

        // when
        when(eventSeatRepository.findAllById(seatIds)).thenReturn(seatsFromDatabase);

        assertThatThrownBy(() -> service.createReservation(userId, eventId, seatIds, now))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("some of given eventSeatIds does not exist");

        // then
        verify(reservationRepository, never()).save(any());
        verify(eventSeatRepository, never()).saveAll(any());
    }
}
