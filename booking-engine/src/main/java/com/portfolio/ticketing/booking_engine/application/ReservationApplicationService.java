package com.portfolio.ticketing.booking_engine.application;

import java.time.Instant;
import java.util.List;

import com.portfolio.ticketing.booking_engine.domain.EventSeat;
import com.portfolio.ticketing.booking_engine.domain.EventSeatRepository;
import com.portfolio.ticketing.booking_engine.domain.Reservation;
import com.portfolio.ticketing.booking_engine.domain.ReservationRepository;
import com.portfolio.ticketing.booking_engine.domain.exception.EventSeatAlreadyLockedException;
import com.portfolio.ticketing.booking_engine.domain.exception.ReservationExpiredException;
import com.portfolio.ticketing.booking_engine.domain.exception.ReservationNotFound;

import jakarta.transaction.Transactional;

@Transactional(rollbackOn = Exception.class)
public class ReservationApplicationService {
    private final ReservationRepository reservationRepository;
    private final EventSeatRepository eventSeatRepository;

    public ReservationApplicationService(ReservationRepository reservationRepository,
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
    public void createReservation(String userId, String eventId, List<String> seatIds, Instant creationTime) {
        Reservation reservation = Reservation.create(userId, eventId, seatIds, creationTime);

        List<EventSeat> eventSeats = eventSeatRepository.findAllById(seatIds);

        if (seatIds.size() != eventSeats.size()) {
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
    public void payReservation(String reservationId, Instant paymentTime) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ReservationNotFound("reservation not found"));

        reservation.confirm(paymentTime);

        reservationRepository.save(reservation);
    }
}
