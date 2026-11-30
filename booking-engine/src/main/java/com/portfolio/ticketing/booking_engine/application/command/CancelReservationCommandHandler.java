package com.portfolio.ticketing.booking_engine.application.command;

import com.portfolio.ticketing.booking_engine.application.command.dto.CancelReservationCommand;
import com.portfolio.ticketing.booking_engine.domain.reservation.Reservation;
import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationId;
import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationRepository;
import com.portfolio.ticketing.booking_engine.domain.reservation.exception.InvalidReservationStatusTransitionException;
import com.portfolio.ticketing.booking_engine.domain.reservation.exception.ReservationInconsistentSeatDataException;
import com.portfolio.ticketing.booking_engine.domain.reservation.exception.ReservationNotFoundException;
import com.portfolio.ticketing.booking_engine.domain.reservation.exception.ReservationOwnershipException;
import com.portfolio.ticketing.booking_engine.domain.seat.Seat;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatRepository;
import com.portfolio.ticketing.booking_engine.domain.seat.exception.InvalidSeatStatusTransitionException;
import com.portfolio.ticketing.booking_engine.domain.shared.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
public class CancelReservationCommandHandler {
    private final ReservationRepository reservationRepository;
    private final SeatRepository seatRepository;

    public CancelReservationCommandHandler(ReservationRepository reservationRepository, SeatRepository seatRepository) {
        this.reservationRepository = reservationRepository;
        this.seatRepository = seatRepository;
    }

    /**
     * Cancels a reservation and frees the associated seats.
     * Orchestrates different seat release strategies based on the payment status:
     * - Locked (unpaid) seats are simply unlocked.
     * - Sold (paid) seats undergo a formal return process.
     *
     * @param command the command containing the reservation ID to cancel and the ID
     *                of the requesting user
     * @throws ReservationNotFoundException                if no reservation is found for the
     *                                                     given ID
     * @throws ReservationOwnershipException               if the requesting user is not the owner
     *                                                     of the reservation
     * @throws InvalidReservationStatusTransitionException if the reservation is in a state that
     *                                                     cannot be cancelled (e.g., already
     *                                                     expired)
     * @throws InvalidSeatStatusTransitionException        if a seat is in an invalid state or
     *                                                     locked by a different reservation
     */
    @Transactional
    public void handle(CancelReservationCommand command) {
        UserId requestingUserId = new UserId(command.requestingUserId());
        ReservationId reservationId = new ReservationId(command.reservationId());

        Reservation reservation = reservationRepository.findById(reservationId).orElseThrow(
                () -> new ReservationNotFoundException(reservationId));

        Set<Seat> seats = seatRepository.findAllById(reservation.getSeatIds());
        if (seats.size() != reservation.getSeatIds().size()) {
            throw new ReservationInconsistentSeatDataException(reservationId);
        }

        reservation.cancel(requestingUserId);

        for (Seat seat : seats) {
            seat.release(reservationId);
        }

        seatRepository.saveAll(seats);
        reservationRepository.save(reservation);
    }
}
