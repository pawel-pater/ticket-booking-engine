package com.portfolio.ticketing.booking_engine.application.command;

import com.portfolio.ticketing.booking_engine.application.command.dto.ExpireReservationCommand;
import com.portfolio.ticketing.booking_engine.domain.reservation.Reservation;
import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationId;
import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationRepository;
import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationStatus;
import com.portfolio.ticketing.booking_engine.domain.reservation.exception.ReservationInconsistentSeatDataException;
import com.portfolio.ticketing.booking_engine.domain.reservation.exception.ReservationNotFoundException;
import com.portfolio.ticketing.booking_engine.domain.seat.Seat;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatRepository;
import com.portfolio.ticketing.booking_engine.domain.seat.exception.InvalidSeatStatusTransitionException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Set;

@Service
public class ExpireReservationCommandHandler {
    private final ReservationRepository reservationRepository;
    private final SeatRepository seatRepository;
    private final Clock clock;

    public ExpireReservationCommandHandler(ReservationRepository reservationRepository, SeatRepository seatRepository,
                                           Clock clock) {
        this.reservationRepository = reservationRepository;
        this.seatRepository = seatRepository;
        this.clock = clock;
    }

    /**
     * Expires a reservation if the payment time window has elapsed.
     * Conditionally unlocks associated seats only if the domain logic
     * confirmed the expiration (preventing unnecessary database updates).
     * This operation is idempotent and safe for repeated executions (e.g., by a
     * Cron job).
     *
     * @param command the command containing the reservation ID
     * @throws ReservationNotFoundException         if no reservation is found for the given
     *                                              ID
     * @throws InvalidSeatStatusTransitionException if an associated seat is already sold
     *                                              and cannot be unlocked
     */
    @Transactional
    public void handle(ExpireReservationCommand command) {
        ReservationId reservationId = new ReservationId(command.reservationId());
        Instant expirationTime = Instant.now(clock);

        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ReservationNotFoundException(reservationId));

        if (reservation.getStatus() == ReservationStatus.EXPIRED) {
            return;
        }

        reservation.expire(expirationTime);

        if (reservation.getStatus() == ReservationStatus.EXPIRED) {
            Set<Seat> seats = seatRepository.findAllById(reservation.getSeatIds());
            if (seats.size() != reservation.getSeatIds().size()) {
                throw new ReservationInconsistentSeatDataException(reservationId);
            }

            for (Seat seat : seats) {
                seat.unlock(reservationId);
            }

            seatRepository.saveAll(seats);
            reservationRepository.save(reservation);
        }
    }
}
