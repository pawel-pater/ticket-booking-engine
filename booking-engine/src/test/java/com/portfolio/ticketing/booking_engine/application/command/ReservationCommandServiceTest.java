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

import com.portfolio.ticketing.booking_engine.application.command.dto.CancelReservationCommand;
import com.portfolio.ticketing.booking_engine.application.command.dto.CreateReservationCommand;
import com.portfolio.ticketing.booking_engine.application.command.dto.ExpireReservationCommand;
import com.portfolio.ticketing.booking_engine.application.command.dto.PayReservationCommand;
import com.portfolio.ticketing.booking_engine.domain.EventSeat;
import com.portfolio.ticketing.booking_engine.domain.EventSeatRepository;
import com.portfolio.ticketing.booking_engine.domain.EventSeatStatus;
import com.portfolio.ticketing.booking_engine.domain.Reservation;
import com.portfolio.ticketing.booking_engine.domain.ReservationRepository;
import com.portfolio.ticketing.booking_engine.domain.ReservationStatus;
import com.portfolio.ticketing.booking_engine.domain.exception.EventSeatNotFoundException;
import com.portfolio.ticketing.booking_engine.domain.exception.EventSeatStatusException;
import com.portfolio.ticketing.booking_engine.domain.exception.ReservationEmptyEventSeatsException;
import com.portfolio.ticketing.booking_engine.domain.exception.ReservationExpiredException;
import com.portfolio.ticketing.booking_engine.domain.exception.ReservationNotFoundException;
import com.portfolio.ticketing.booking_engine.domain.exception.ReservationOwnershipException;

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

        CreateReservationCommand command = new CreateReservationCommand(userId, eventId, seatIds);

        List<EventSeat> seatsFromDatabase = List.of(seat1, seat2);

        when(eventSeatRepository.findAllById(seatIds)).thenReturn(seatsFromDatabase);

        // when
        System.out.println("Z KOMENDY: " + command.eventId());
        System.out.println("Z FOTELA: " + seat1.getEventId());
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
                .isInstanceOf(EventSeatStatusException.class)
                .hasMessage("seat " + seat2.getSeatId() + " is already locked!");

        // then
        verify(reservationRepository, never()).save(any());
        verify(eventSeatRepository, never()).saveAll(seatsFromDatabase);
    }

    @Test
    void shouldThrowEventSeatNotFoundExceptionWhenEventSeatDoesNotExist() {
        // given
        String userId = "user-123";
        String eventId = "event-1";

        String randomId = UUID.randomUUID().toString();
        EventSeat seat1 = EventSeat.create(eventId, "A-1");

        List<String> seatIds = List.of(seat1.getSeatId(), randomId);
        List<EventSeat> seatsFromDatabase = List.of(seat1);

        CreateReservationCommand command = new CreateReservationCommand(userId, eventId, seatIds);

        when(eventSeatRepository.findAllById(seatIds)).thenReturn(seatsFromDatabase);

        // when
        assertThatThrownBy(() -> service.createReservation(command))
                .isInstanceOf(EventSeatNotFoundException.class)
                .hasMessage("some of requested eventSeatIds does not exist: [" + randomId + "]");

        // then
        verify(reservationRepository, never()).save(any());
        verify(eventSeatRepository, never()).saveAll(any());
    }

    @Test
    void shouldThrowExceptionWhenSeatsDoNotBelongToEvent() {
        // given
        String userId = "user-123";
        String requestedEventId = "event-1";
        String differentEventId = "event-2";

        EventSeat seat1 = EventSeat.create(requestedEventId, "A-1");
        EventSeat seat2 = EventSeat.create(differentEventId, "A-2");

        List<String> seatIds = List.of(seat1.getSeatId(), seat2.getSeatId());
        List<EventSeat> seatsFromDatabase = List.of(seat1, seat2);

        CreateReservationCommand command = new CreateReservationCommand(userId, requestedEventId, seatIds);

        when(eventSeatRepository.findAllById(seatIds)).thenReturn(seatsFromDatabase);

        // when & then
        assertThatThrownBy(() -> service.createReservation(command))
                .isInstanceOf(EventSeatStatusException.class)
                .hasMessage("some of the seats do not belong to the event");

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

        EventSeat seat1 = EventSeat.create(eventId, "A-1");
        EventSeat seat2 = EventSeat.create(eventId, "A-2");
        seat1.lockFor(reservationId);
        seat2.lockFor(reservationId);
        List<EventSeat> seatsFromDatabase = List.of(seat1, seat2);

        PayReservationCommand payCommand = new PayReservationCommand(
                reservationId,
                userId,
                Instant.now().plus(10, ChronoUnit.MINUTES));

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
        when(eventSeatRepository.findAllById(seatIds)).thenReturn(seatsFromDatabase);

        ArgumentCaptor<Reservation> captor = ArgumentCaptor.forClass(Reservation.class);

        // when
        service.payReservation(payCommand);

        // then
        verify(reservationRepository, times(1)).save(captor.capture());
        Reservation capturedReservation = captor.getValue();
        assertThat(capturedReservation.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);

        verify(eventSeatRepository, times(1)).saveAll(seatsFromDatabase);

        assertThat(seat1.getStatus()).isEqualTo(EventSeatStatus.SOLD);
        assertThat(seat2.getStatus()).isEqualTo(EventSeatStatus.SOLD);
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

        PayReservationCommand payCommand = new PayReservationCommand(reservationId, userId,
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
        String userId = "user-123";
        PayReservationCommand payCommand = new PayReservationCommand(reservationId, userId,
                Instant.now().plus(10, ChronoUnit.MINUTES));

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.empty());

        // when
        assertThatThrownBy(() -> service.payReservation(payCommand))
                .isInstanceOf(ReservationNotFoundException.class)
                .hasMessage("reservation not found");

        // then
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void shouldThrowReservationOwnershipExceptionWhenPaidByDifferentUser() {
        // given
        String ownerId = "user-123";
        String otherUserId = UUID.randomUUID().toString();
        Instant creationTime = Instant.now();
        List<String> seatIds = List.of("A-1");
        Reservation reservation = Reservation.create(ownerId, "event-1", seatIds, creationTime);

        PayReservationCommand payCommand = new PayReservationCommand(
                reservation.getReservationId(),
                otherUserId,
                creationTime.plus(5, ChronoUnit.MINUTES));

        when(reservationRepository.findById(reservation.getReservationId())).thenReturn(Optional.of(reservation));

        // when & then
        assertThatThrownBy(() -> service.payReservation(payCommand))
                .isInstanceOf(ReservationOwnershipException.class)
                .hasMessageContaining(
                        "user " + otherUserId + " is not the owner of reservation " + reservation.getReservationId());

        verify(reservationRepository, never()).save(any());
    }

    @Test
    void shouldThrowEmptyReservationSeatsException() {
        // given
        CreateReservationCommand createCommand = new CreateReservationCommand("user-123", "event-1", List.of());

        // when & then
        assertThatThrownBy(() -> service.createReservation(createCommand))
                .isInstanceOf(ReservationEmptyEventSeatsException.class)
                .hasMessage("reservation must have at least one seat");
    }

    @Test
    void shouldCancelPendingReservationAndUnlockSeats() {
        // given
        String userId = "user-123";
        String eventId = "event-1";
        List<String> seatIds = List.of("A-1", "A-2");

        Reservation reservation = Reservation.create(userId, eventId, seatIds, Instant.now());
        String reservationId = reservation.getReservationId();

        EventSeat seat1 = EventSeat.create(eventId, "A-1");
        EventSeat seat2 = EventSeat.create(eventId, "A-2");
        seat1.lockFor(reservationId);
        seat2.lockFor(reservationId);
        List<EventSeat> seats = List.of(seat1, seat2);

        CancelReservationCommand command = new CancelReservationCommand(reservationId, userId);

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
        when(eventSeatRepository.findAllById(seatIds)).thenReturn(seats);

        // when
        service.cancelReservation(command);

        // then
        verify(reservationRepository, times(1)).save(reservation);
        verify(eventSeatRepository, times(1)).saveAll(seats);

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
        assertThat(seat1.getStatus()).isEqualTo(EventSeatStatus.AVAILABLE);
        assertThat(seat1.getLockedByReservationId()).isNull();
    }

    @Test
    void shouldCancelConfirmedReservationAndReturnSeats() {
        // given
        String userId = "user-123";
        String eventId = "event-1";
        List<String> seatIds = List.of("A-1", "A-2");

        Reservation reservation = Reservation.create(userId, eventId, seatIds, Instant.now());
        reservation.confirm(userId, Instant.now());
        String reservationId = reservation.getReservationId();

        EventSeat seat1 = EventSeat.create(eventId, "A-1");
        EventSeat seat2 = EventSeat.create(eventId, "A-2");
        seat1.lockFor(reservationId);
        seat1.sold();
        seat2.lockFor(reservationId);
        seat2.sold();
        List<EventSeat> seats = List.of(seat1, seat2);

        CancelReservationCommand command = new CancelReservationCommand(reservationId, userId);

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
        when(eventSeatRepository.findAllById(seatIds)).thenReturn(seats);

        // when
        service.cancelReservation(command);

        // then
        verify(reservationRepository, times(1)).save(reservation);
        verify(eventSeatRepository, times(1)).saveAll(seats);

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CANCELLED);

        assertThat(seat1.getStatus()).isEqualTo(EventSeatStatus.AVAILABLE);
        assertThat(seat1.getLockedByReservationId()).isNull();
    }

    @Test
    void shouldExpireReservationAndUnlockSeats() {
        // given
        String userId = "user-123";
        String eventId = "event-1";
        List<String> seatIds = List.of("A-1", "A-2");
        Instant creationTime = Instant.now().minus(20, ChronoUnit.MINUTES);

        Reservation reservation = Reservation.create(userId, eventId, seatIds, creationTime);
        String reservationId = reservation.getReservationId();

        EventSeat seat1 = EventSeat.create(eventId, "A-1");
        EventSeat seat2 = EventSeat.create(eventId, "A-2");
        seat1.lockFor(reservationId);
        seat2.lockFor(reservationId);
        List<EventSeat> seats = List.of(seat1, seat2);

        Instant expireTime = Instant.now();
        ExpireReservationCommand command = new ExpireReservationCommand(reservationId, expireTime);

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
        when(eventSeatRepository.findAllById(seatIds)).thenReturn(seats);

        // when
        service.expireReservation(command);

        // then
        verify(reservationRepository, times(1)).save(reservation);
        verify(eventSeatRepository, times(1)).saveAll(seats);

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.EXPIRED);
        assertThat(seat1.getStatus()).isEqualTo(EventSeatStatus.AVAILABLE);
    }
}
