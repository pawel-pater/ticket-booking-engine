package com.portfolio.ticketing.booking_engine.application.command;

import com.portfolio.ticketing.booking_engine.application.command.dto.CreateReservationCommand;
import com.portfolio.ticketing.booking_engine.application.port.EventBookingPort;
import com.portfolio.ticketing.booking_engine.domain.reservation.Reservation;
import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationRepository;
import com.portfolio.ticketing.booking_engine.domain.reservation.exception.ReservationEmptySeatsException;
import com.portfolio.ticketing.booking_engine.domain.seat.Seat;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatId;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatRepository;
import com.portfolio.ticketing.booking_engine.domain.seat.exception.SeatNotFoundException;
import com.portfolio.ticketing.booking_engine.domain.seat.exception.SeatStatusException;
import com.portfolio.ticketing.booking_engine.domain.shared.EventId;
import com.portfolio.ticketing.booking_engine.domain.shared.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Collections;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CreateReservationCommandHandler {
    private final ReservationRepository reservationRepository;
    private final SeatRepository seatRepository;
    private final EventBookingPort eventBookingPort;
    private final Clock clock;

    public CreateReservationCommandHandler(ReservationRepository reservationRepository, SeatRepository seatRepository,
                                           EventBookingPort eventBookingPort, Clock clock) {
        this.reservationRepository = reservationRepository;
        this.seatRepository = seatRepository;
        this.eventBookingPort = eventBookingPort;
        this.clock = clock;
    }

    /**
     * Creates a new reservation and locks the selected event seats.
     *
     * @param command the command containing user ID, event ID, and seat IDs to
     *                reserve
     * @throws SeatNotFoundException          if the provided seat IDs do not
     *                                        exist
     * @throws SeatStatusException            if at least one of the seats is
     *                                        not available or not belong to
     *                                        the event
     * @throws ReservationEmptySeatsException if no seat IDs are provided
     */
    @Transactional(rollbackFor = Exception.class)
    public UUID handle(CreateReservationCommand command) {
        UserId userId = new UserId(command.userId());
        EventId eventId = new EventId(command.eventId());
        Instant createdTime = Instant.now(clock);

        eventBookingPort.assertEventCanAcceptReservations(eventId);

        Set<SeatId> seatIds = command.seatIds() == null ? Collections.emptySet()
                : command.seatIds().stream().map(SeatId::new).collect(Collectors.toSet());

        Reservation reservation = Reservation.create(userId, eventId, seatIds, createdTime);

        Set<Seat> seats = seatRepository.findAllById(seatIds);

        if (seatIds.size() != seats.size()) {
            Set<SeatId> existingIds = seats.stream().map(Seat::getSeatId)
                    .collect(Collectors.toSet());
            Set<SeatId> missingIds = seatIds.stream().filter(id -> !existingIds.contains(id))
                    .collect(Collectors.toSet());
            throw new SeatNotFoundException(
                    "some of requested seatIds does not exist: " + missingIds.toString());
        }

        for (Seat seat : seats) {
            seat.lockFor(reservation.getReservationId(), eventId);
        }

        seatRepository.saveAll(seats);
        reservationRepository.save(reservation);
        return reservation.getReservationId().value();
    }
}
