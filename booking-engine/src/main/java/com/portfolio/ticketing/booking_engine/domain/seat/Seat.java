package com.portfolio.ticketing.booking_engine.domain.seat;

import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationId;
import com.portfolio.ticketing.booking_engine.domain.seat.exception.SeatStatusException;
import com.portfolio.ticketing.booking_engine.domain.shared.EventId;

import lombok.Getter;

/**
 * Represents a seat for an event, which can be locked for a reservation.
 */
@Getter
public class Seat {
    private final SeatId seatId;
    private final EventId eventId;
    private final String seatNumber;
    private SeatStatus status;
    private ReservationId lockedByReservationId;
    private Long version;

    Seat(SeatId seatId, EventId eventId, String seatNumber, SeatStatus status,
            ReservationId lockedByReservationId, Long version) {
        this.seatId = seatId;
        this.eventId = eventId;
        this.seatNumber = seatNumber;
        this.status = status;
        this.lockedByReservationId = lockedByReservationId;
        this.version = version;
    }

    /**
     * Creates a new, available seat for the specified event.
     * 
     * @param seatId  the ID of the seat generated as a UUID in other contexts
     * @param eventId the ID of the event
     * @return a new Seat
     */
    public static Seat create(SeatId seatId, EventId eventId, String seatNumber) {
        return new Seat(seatId, eventId, seatNumber, SeatStatus.AVAILABLE, null, null);
    }

    public static Seat restore(SeatId id, EventId eventId, String seatNumber, SeatStatus status,
            ReservationId reservationId, Long version) {
        return new Seat(id, eventId, seatNumber, status, reservationId, version);
    }

    /**
     * change seat status to locked for a given reservation
     * It is a second life cycle for the seat after it has been created and is
     * initially available.
     * 
     * @param reservationId the ID of the reservation for which the seat is being
     *                      locked
     * @throws SeatStatusException if the seat is already locked
     */
    public void lockFor(ReservationId reservationId, EventId reservationEventId) {
        if (!this.eventId.equals(reservationEventId)) {
            throw new SeatStatusException(
                    "seat " + this.seatId.value() + " does not belong to this event " + reservationEventId.value());
        }

        if (this.status != SeatStatus.AVAILABLE)
            throw new SeatStatusException("seat " + this.seatId + " is already locked!");

        this.status = SeatStatus.LOCKED;
        this.lockedByReservationId = reservationId;
    }

    /**
     * Releases the seat back to the available pool.
     * 
     * @param targetReservationId the ID of the reservation that is supposedly
     *                            holding the lock
     * @throws SeatStatusException if the seat is already sold
     */
    public void unlock(ReservationId targetReservationId) {
        if (this.status == SeatStatus.AVAILABLE) {
            return;
        }

        if (this.status == SeatStatus.SOLD) {
            throw new SeatStatusException("cannot unlock a sold event seat");
        }

        if (this.lockedByReservationId != null && !this.lockedByReservationId.equals(targetReservationId)) {
            throw new SeatStatusException("cannot unlock a seat locked by a different reservation");
        }

        this.status = SeatStatus.AVAILABLE;
        this.lockedByReservationId = null;
    }

    /**
     * Releases the seat back to the available pool due to user cancellation.
     * Works for both LOCKED (cancelling unpaid) and SOLD (refunding paid) seats.
     */
    public void release(ReservationId targetReservationId) {
        if (this.status == SeatStatus.AVAILABLE) {
            return;
        }

        if (this.lockedByReservationId == null || !this.lockedByReservationId.equals(targetReservationId)) {
            throw new SeatStatusException("cannot release a seat locked by a different reservation");
        }

        this.status = SeatStatus.AVAILABLE;
        this.lockedByReservationId = null;
    }

    /**
     * Marks the seat as permanently sold, finalizing the reservation lifecycle.
     * Includes invariant protection to ensure a seat cannot be sold without being
     * previously locked by a valid reservation, and only by the reservation that
     * holds the lock.
     * 
     * @param confirmingReservationId the ID of the reservation that is trying to
     *                                finalize the purchase
     * @throws SeatStatusException   if the seat is not in a LOCKED state or locked
     *                               by someone else
     * @throws IllegalStateException if data is corrupted (locked state without a
     *                               reservation ID)
     */
    public void sold(ReservationId confirmingReservationId) {
        if (this.status == SeatStatus.AVAILABLE) {
            throw new SeatStatusException("cannot sell event seat which is not locked");
        }

        if (this.status == SeatStatus.SOLD) {
            throw new SeatStatusException("cannot sell event seat which is already sold");
        }

        if (this.lockedByReservationId == null) {
            throw new IllegalStateException("cannot sell a locked seat that has no reservation ID assigned");
        }

        if (!this.lockedByReservationId.equals(confirmingReservationId)) {
            throw new SeatStatusException("seat is locked by a different reservation");
        }

        this.status = SeatStatus.SOLD;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;

        Seat that = (Seat) o;
        return seatId != null && seatId.equals(that.seatId);
    }

    @Override
    public int hashCode() {
        return seatId != null ? seatId.hashCode() : 0;
    }
}
