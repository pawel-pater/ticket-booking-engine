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
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.portfolio.ticketing.booking_engine.application.command.dto.CreateReservationCommand;
import com.portfolio.ticketing.booking_engine.application.command.dto.PayReservationCommand;
import com.portfolio.ticketing.booking_engine.domain.EventSeat;
import com.portfolio.ticketing.booking_engine.domain.EventSeatRepository;
import com.portfolio.ticketing.booking_engine.domain.Reservation;
import com.portfolio.ticketing.booking_engine.domain.ReservationRepository;
import com.portfolio.ticketing.booking_engine.domain.ReservationStatus;
import com.portfolio.ticketing.booking_engine.domain.exception.EventSeatAlreadyLockedException;
import com.portfolio.ticketing.booking_engine.domain.exception.ReservationExpiredException;
import com.portfolio.ticketing.booking_engine.domain.exception.ReservationNotFound;

public class ReservationCommandServiceTest {
    private final ReservationRepository reservationRepository = mock(ReservationRepository.class);
    private final EventSeatRepository eventSeatRepository = mock(EventSeatRepository.class);
    private final ReservationCommandService service = new ReservationCommandService(reservationRepository,
            eventSeatRepository);

    @Test
    void shouldCreateAndSaveNewReservation() {
        // given
        String eventId = "event-1";
        String userId = "user-123";
        EventSeat seat1 = EventSeat.create(eventId, "A-1");
        EventSeat seat2 = EventSeat.create(eventId, "A-2");
        List<String> seatIds = List.of(seat1.getSeatId(), seat2.getSeatId());
        Instant now = Instant.now();

        CreateReservationCommand command = new CreateReservationCommand(userId, eventId, seatIds);

        List<EventSeat> seatsFromDatabase = List.of(seat1, seat2);

        when(eventSeatRepository.findAllById(seatIds)).thenReturn(seatsFromDatabase);

        // when
        service.createReservation(command);

        // then
        ArgumentCaptor<Reservation> captor = ArgumentCaptor.forClass(Reservation.class);
        verify(reservationRepository, times(1)).save(captor.capture());

        Reservation savedReservation = captor.getValue();
        assertThat(savedReservation.getUserId()).isEqualTo(command.userId());
        assertThat(savedReservation.getEventId()).isEqualTo(command.eventId());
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

        CreateReservationCommand command = new CreateReservationCommand(userId, eventId, seatIds);

        String previousReservationId = "reservation-id";
        seat2.lockFor(previousReservationId);

        when(eventSeatRepository.findAllById(seatIds)).thenReturn(seatsFromDatabase);

        // when
        assertThatThrownBy(() -> service.createReservation(command))
                .isInstanceOf(EventSeatAlreadyLockedException.class)
                .hasMessage("seat " + seat2.getSeatId() + " is already locked!");

        // then
        verify(reservationRepository, never()).save(any());
        verify(eventSeatRepository, never()).saveAll(seatsFromDatabase);
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenEventSeatDoesNotExist() {
        // given
        String userId = "user-123";
        String eventId = "event-1";
        Instant now = Instant.now();

        String randomId = UUID.randomUUID().toString();
        EventSeat seat1 = EventSeat.create(eventId, "A-1");

        List<String> seatIds = List.of(seat1.getSeatId(), randomId);
        List<EventSeat> seatsFromDatabase = List.of(seat1);

        CreateReservationCommand command = new CreateReservationCommand(userId, eventId, seatIds);

        when(eventSeatRepository.findAllById(seatIds)).thenReturn(seatsFromDatabase);

        // when
        assertThatThrownBy(() -> service.createReservation(command))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("some of given eventSeatIds does not exist");

        // then
        verify(reservationRepository, never()).save(any());
        verify(eventSeatRepository, never()).saveAll(any());
    }

    @Test
    void shouldPayReservation() {
        // given
        String userId = "user-123";
        String eventId = "event-1";
        Instant creationTime = Instant.now();
        List<String> seatIds = List.of("A-1", "A-2");
        Reservation reservation = Reservation.create(userId, eventId, seatIds, creationTime);
        String reservationId = reservation.getReservationId();

        PayReservationCommand payCommand = new PayReservationCommand(reservationId,
                Instant.now().plus(10, ChronoUnit.MINUTES));

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
        ArgumentCaptor<Reservation> captor = ArgumentCaptor.forClass(Reservation.class);

        // when
        service.payReservation(payCommand);

        // then
        verify(reservationRepository, times(1)).save(captor.capture());
        Reservation capturedReservation = captor.getValue();
        assertThat(capturedReservation.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);
    }

    @Test
    void shouldThrowReservationExpiredException() {
        // given
        String userId = "user-123";
        String eventId = "event-1";
        Instant creationTime = Instant.now();
        List<String> seatIds = List.of("A-1", "A-2");
        Reservation reservation = Reservation.create(userId, eventId, seatIds, creationTime);
        String reservationId = reservation.getReservationId();

        PayReservationCommand payCommand = new PayReservationCommand(reservationId,
                Instant.now().plus(31, ChronoUnit.MINUTES));

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));

        // when
        assertThatThrownBy(() -> service.payReservation(payCommand))
                .isInstanceOf(ReservationExpiredException.class)
                .hasMessage("reservation " + reservationId + " expired");

        // then
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void shouldThrowReservationNotFound() {
        // given
        String reservationId = UUID.randomUUID().toString();
        PayReservationCommand payCommand = new PayReservationCommand(reservationId,
                Instant.now().plus(10, ChronoUnit.MINUTES));

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.empty());

        // when
        assertThatThrownBy(() -> service.payReservation(payCommand))
                .isInstanceOf(ReservationNotFound.class)
                .hasMessage("reservation not found");

        // then
        verify(reservationRepository, never()).save(any());
    }
}
