package com.portfolio.ticketing.booking_engine.application;

import java.time.Instant;
import java.util.List;

import com.portfolio.ticketing.booking_engine.domain.EventSeat;
import com.portfolio.ticketing.booking_engine.domain.EventSeatRepository;
import com.portfolio.ticketing.booking_engine.domain.Reservation;
import com.portfolio.ticketing.booking_engine.domain.ReservationRepository;
import com.portfolio.ticketing.booking_engine.domain.exception.ReservationNotFound;

public class ReservationApplicationService {
    private final ReservationRepository reservationRepository;
    private final EventSeatRepository eventSeatRepository;

    public ReservationApplicationService(ReservationRepository reservationRepository,
            EventSeatRepository eventSeatRepository) {
        this.reservationRepository = reservationRepository;
        this.eventSeatRepository = eventSeatRepository;
    }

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

    public void payReservation(String reservationId, Instant paymentTime) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ReservationNotFound("reservation not found"));

        reservation.confirm(paymentTime);

        reservationRepository.save(reservation);
    }
}
