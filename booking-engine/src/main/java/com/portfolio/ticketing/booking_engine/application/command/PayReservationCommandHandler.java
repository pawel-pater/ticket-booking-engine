package com.portfolio.ticketing.booking_engine.application.command;

import com.portfolio.ticketing.booking_engine.application.command.dto.PayReservationCommand;
import com.portfolio.ticketing.booking_engine.domain.reservation.Reservation;
import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationId;
import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationRepository;
import com.portfolio.ticketing.booking_engine.domain.reservation.exception.ReservationExpiredException;
import com.portfolio.ticketing.booking_engine.domain.reservation.exception.ReservationInconsistentSeatDataException;
import com.portfolio.ticketing.booking_engine.domain.reservation.exception.ReservationNotFoundException;
import com.portfolio.ticketing.booking_engine.domain.reservation.exception.ReservationOwnershipException;
import com.portfolio.ticketing.booking_engine.domain.seat.Seat;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatRepository;
import com.portfolio.ticketing.booking_engine.domain.seat.exception.InvalidSeatStatusTransitionException;
import com.portfolio.ticketing.booking_engine.domain.seat.exception.SeatCorruptedStateException;
import com.portfolio.ticketing.booking_engine.domain.shared.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Set;

@Service
public class PayReservationCommandHandler {
    private final ReservationRepository reservationRepository;
    private final SeatRepository seatRepository;
    private final Clock clock;

    public PayReservationCommandHandler(ReservationRepository reservationRepository, SeatRepository seatRepository,
                                        Clock clock) {
        this.reservationRepository = reservationRepository;
        this.seatRepository = seatRepository;
        this.clock = clock;
    }

    /**
     * Confirms the payment for a reservation.
     *
     * @param command the command containing reservation ID and requesting user ID
     * @throws ReservationNotFoundException         if a reservation with the given ID does
     *                                              not exist
     * @throws ReservationExpiredException          if the payment is made after the
     *                                              expiration threshold
     * @throws ReservationOwnershipException        if the requesting user is not a owner
     *                                              of reservation
     * @throws InvalidSeatStatusTransitionException if a seat is not locked, is already
     *                                              sold, or is locked by a different
     *                                              reservation
     * @throws SeatCorruptedStateException          if a seat's data is corrupted (e.g.,
     *                                              locked state without an assigned
     *                                              reservation ID)
     */
    @Transactional(rollbackFor = Exception.class)
    public void handle(PayReservationCommand command) {
        ReservationId reservationId = new ReservationId(command.reservationId());
        UserId requestingUserId = new UserId(command.requestingUserId());
        Instant paymentTime = Instant.now(clock);

        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ReservationNotFoundException(reservationId));
        Set<Seat> seats = seatRepository.findAllById(reservation.getSeatIds());

        if (seats.size() != reservation.getSeatIds().size()) {
            throw new ReservationInconsistentSeatDataException(reservationId);
        }

        reservation.confirm(requestingUserId, paymentTime);

        for (Seat seat : seats) {
            seat.sold(reservation.getReservationId());
        }

        seatRepository.saveAll(seats);
        reservationRepository.save(reservation);
    }
}
