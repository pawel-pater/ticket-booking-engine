package com.portfolio.ticketing.booking_engine.application.command;

import java.time.Instant;
import java.util.List;

import com.portfolio.ticketing.booking_engine.application.command.dto.CreateReservationCommand;
import com.portfolio.ticketing.booking_engine.application.command.dto.PayReservationCommand;
import com.portfolio.ticketing.booking_engine.domain.EventSeat;
import com.portfolio.ticketing.booking_engine.domain.EventSeatRepository;
import com.portfolio.ticketing.booking_engine.domain.Reservation;
import com.portfolio.ticketing.booking_engine.domain.ReservationRepository;
import com.portfolio.ticketing.booking_engine.domain.exception.EventSeatAlreadyLockedException;
import com.portfolio.ticketing.booking_engine.domain.exception.ReservationExpiredException;
import com.portfolio.ticketing.booking_engine.domain.exception.ReservationNotFound;

import jakarta.transaction.Transactional;

@Transactional(rollbackOn = Exception.class)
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
     * @param userId       ID of the user making the reservation
     * @param eventId      ID of the event
     * @param seatIds      list of seat identifiers to reserve
     * @param creationTime time the reservation is created
     * @throws IllegalArgumentException        if the provided seat IDs do not exist
     * @throws EventSeatAlreadyLockedException if at least one of the seats is
     *                                         already locked
     */
    public void createReservation(CreateReservationCommand command) {
        Reservation reservation = Reservation.create(command.userId(), command.eventId(), command.seatIds(),
                Instant.now());

        List<EventSeat> eventSeats = eventSeatRepository.findAllById(command.seatIds());

        if (command.seatIds().size() != eventSeats.size()) {
            throw new IllegalArgumentException("some of given eventSeatIds does not exist");
        }

        for (EventSeat seat : eventSeats) {
            seat.lockFor(reservation.getReservationId());
        }

        eventSeatRepository.saveAll(eventSeats);
        reservationRepository.save(reservation);
    }

    /**
     * Confirms the payment for a reservation.
     *
     * @param reservationId ID of the reservation to be paid
     * @param paymentTime   time the payment is confirmed
     * @throws ReservationNotFound         if a reservation with the given ID does
     *                                     not exist
     * @throws ReservationExpiredException if the payment is made after the
     *                                     expiration threshold
     */
    public void payReservation(PayReservationCommand command) {
        Reservation reservation = reservationRepository.findById(command.reservationId())
                .orElseThrow(() -> new ReservationNotFound("reservation not found"));

        reservation.confirm(command.paymentTime());

        reservationRepository.save(reservation);
    }
}
