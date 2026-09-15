package com.portfolio.ticketing.booking_engine.application.command;

import java.time.Instant;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

/**
 * Application Service for orchestrating Reservation-related use cases.
 * Acts as a transactional boundary. Responsible for fetching aggregates,
 * delegating business logic to the Domain, and persisting state changes.
 * Does not contain core business rules.
 */

@Transactional(rollbackFor = Exception.class)
@Service
public class ReservationCommandService {
    private final ReservationRepository reservationRepository;
    private final EventSeatRepository eventSeatRepository;

    public ReservationCommandService(ReservationRepository reservationRepository,
            EventSeatRepository eventSeatRepository) {
        this.reservationRepository = reservationRepository;
        this.eventSeatRepository = eventSeatRepository;
    }

    /**
     * Creates a new reservation and locks the selected event seats.
     *
     * @param command the command containing user ID, event ID, and seat IDs to
     *                reserve
     * @throws EventSeatNotFoundException          if the provided seat IDs do not
     *                                             exist
     * @throws EventSeatStatusException            if at least one of the seats is
     *                                             not available
     *
     * @throws ReservationEmptyEventSeatsException if no seat IDs are provided
     */
    public String createReservation(CreateReservationCommand command) {
        if (command.seatIds().isEmpty() || command.seatIds() == null) {
            throw new ReservationEmptyEventSeatsException("reservation must have at least one seat");
        }

        Reservation reservation = Reservation.create(command.userId(), command.eventId(), command.seatIds(),
                Instant.now());

        Set<EventSeat> eventSeats = eventSeatRepository.findAllById(command.seatIds());

        if (command.seatIds().size() != eventSeats.size()) {
            Set<String> existingIds = eventSeats.stream().map(eventSeat -> eventSeat.getSeatId())
                    .collect(Collectors.toSet());
            Set<String> missingIds = command.seatIds().stream().filter(id -> !existingIds.contains(id))
                    .collect(Collectors.toSet());
            throw new EventSeatNotFoundException(
                    "some of requested eventSeatIds does not exist: " + missingIds.toString());
        }

        Boolean belongToEvent = eventSeats.stream().allMatch(seat -> seat.getEventId().equals(command.eventId()));

        if (!belongToEvent) {
            throw new EventSeatStatusException("some of the seats do not belong to the event");
        }

        for (EventSeat seat : eventSeats) {
            seat.lockFor(reservation.getReservationId());
        }

        eventSeatRepository.saveAll(eventSeats);
        reservationRepository.save(reservation);
        return reservation.getReservationId();
    }

    /**
     * Confirms the payment for a reservation.
     *
     * @param command the command containing reservation ID, requesting user ID and
     *                payment time
     * @throws ReservationNotFoundException  if a reservation with the given ID does
     *                                       not exist
     * @throws ReservationExpiredException   if the payment is made after the
     *                                       expiration threshold
     * @throws ReservationOwnershipException if the requesting user is not a owner
     *                                       of reservation
     */
    public void payReservation(PayReservationCommand command) {
        Reservation reservation = reservationRepository.findById(command.reservationId())
                .orElseThrow(() -> new ReservationNotFoundException("reservation not found"));

        reservation.confirm(command.requestingUserId(), command.paymentTime());

        Set<EventSeat> eventSeats = eventSeatRepository.findAllById(reservation.getEventSeatIds());
        for (EventSeat seat : eventSeats) {
            seat.sold();
        }

        eventSeatRepository.saveAll(eventSeats);
        reservationRepository.save(reservation);
    }

    /**
     * Cancels a reservation and frees the associated seats.
     * Orchestrates different seat release strategies based on the payment status:
     * - Locked (unpaid) seats are simply unlocked.
     * - Sold (paid) seats undergo a formal return process.
     */
    public void cancelReservation(CancelReservationCommand command) {
        Reservation reservation = reservationRepository.findById(command.reservationId()).orElseThrow(
                () -> new ReservationNotFoundException("reservation " + command.reservationId() + " not found"));

        reservation.cancel(command.requestingUserId());

        Set<EventSeat> seats = eventSeatRepository.findAllById(reservation.getEventSeatIds());

        for (EventSeat seat : seats) {
            if (seat.getStatus() == EventSeatStatus.SOLD) {
                seat.returnSeat();
            } else if (seat.getStatus() == EventSeatStatus.LOCKED) {
                seat.unlock();
            }
        }

        eventSeatRepository.saveAll(seats);
        reservationRepository.save(reservation);
    }

    /**
     * Expires a reservation if the payment time window has elapsed.
     * Conditionally unlocks associated seats only if the domain logic
     * confirmed the expiration (preventing unnecessary database updates).
     */
    public void expireReservation(ExpireReservationCommand command) {
        Reservation reservation = reservationRepository.findById(command.reservationId()).orElseThrow(
                () -> new ReservationNotFoundException("reservation " + command.reservationId() + " not found"));

        if (reservation.getStatus() == ReservationStatus.EXPIRED)
            return;

        reservation.expire(command.expirationTime());

        if (reservation.getStatus() == ReservationStatus.EXPIRED) {
            Set<EventSeat> seats = eventSeatRepository.findAllById(reservation.getEventSeatIds());

            for (EventSeat seat : seats) {
                seat.unlock();
            }

            eventSeatRepository.saveAll(seats);
            reservationRepository.save(reservation);
        }
    }
}
