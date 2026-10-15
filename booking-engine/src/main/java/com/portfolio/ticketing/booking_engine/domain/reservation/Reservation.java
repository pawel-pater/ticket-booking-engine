package com.portfolio.ticketing.booking_engine.domain.reservation;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Set;
import java.util.UUID;

import com.portfolio.ticketing.booking_engine.domain.reservation.exception.ReservationEmptySeatsException;
import com.portfolio.ticketing.booking_engine.domain.reservation.exception.ReservationExpiredException;
import com.portfolio.ticketing.booking_engine.domain.reservation.exception.ReservationOwnershipException;
import com.portfolio.ticketing.booking_engine.domain.reservation.exception.ReservationStatusException;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatId;
import com.portfolio.ticketing.booking_engine.domain.shared.EventId;
import com.portfolio.ticketing.booking_engine.domain.shared.UserId;

import lombok.Getter;

/**
 * Represents a reservation for event seats.
 * Change status to confirmed is allowed when payment was done before expiration
 * time (15 minutes)
 */
@Getter
public class Reservation {
    private final ReservationId reservationId;
    private final UserId userId;
    private final EventId eventId;
    private final Set<SeatId> seatIds;
    private final Instant expiredAt;
    private ReservationStatus status;
    private Long version;

    Reservation(ReservationId reservationId, UserId userId, EventId eventId, Set<SeatId> seatIds,
            Instant expiredAt, ReservationStatus status, Long version) {
        this.reservationId = reservationId;
        this.userId = userId;
        this.eventId = eventId;
        this.seatIds = seatIds;
        this.expiredAt = expiredAt;
        this.status = status;
        this.version = version;
    }

    /**
     * method for creating a first cycle of life for reservation
     * add 15 minutes to expiration time
     * 
     * @param userId  the ID of the user making the reservation
     * @param eventId the ID of the event for which the reservation is made
     * @param seatIds the set of seat IDs being reserved
     * @param now     the current time used to calculate the expiration time
     * @return a new Reservation instance with the specified details and an
     *         expiration time 15 minutes from now
     * @throws ReservationEmptySeatsException if the set of seat IDs is empty
     *                                        or null
     */
    public static Reservation create(UserId userId, EventId eventId, Set<SeatId> seatIds, Instant now) {
        if (seatIds == null || seatIds.isEmpty()) {
            throw new ReservationEmptySeatsException("reservation must have at least one seat");
        }

        ReservationId id = new ReservationId(UUID.randomUUID());
        Instant expiredAt = now.plus(15, ChronoUnit.MINUTES);

        return new Reservation(id, userId, eventId, Set.copyOf(seatIds), expiredAt, ReservationStatus.PENDING_PAYMENT,
                null);
    }

    public static Reservation restore(ReservationId id, UserId userId, EventId eventId, Set<SeatId> seatIds,
            Instant expiredAt,
            ReservationStatus status, Long version) {
        return new Reservation(id, userId, eventId, Set.copyOf(seatIds), expiredAt, status, version);
    }

    /**
     * confirm reservation when payment was done
     * 
     * @param requestingUserId ID of user who want to confirm a reservation
     * @param paymentTime      the payment time
     * 
     * @throws ReservationExpiredException   if the reservation expired
     * @throws ReservationOwnershipException if user is not the owner of reservation
     */
    public void confirm(UserId requestingUserId, Instant paymentTime) {
        if (!this.userId.equals(requestingUserId)) {
            throw new ReservationOwnershipException(
                    "user " + requestingUserId.value() + " is not the owner of reservation "
                            + this.reservationId.value());
        }

        if (!paymentTime.isBefore(this.expiredAt)) {
            throw new ReservationExpiredException("reservation " + this.reservationId.value() + " expired");
        }

        if (this.status != ReservationStatus.PENDING_PAYMENT) {
            throw new ReservationStatusException("only pending reservations can be confirmed");
        }

        this.status = ReservationStatus.CONFIRMED;
    }

    /**
     * Cancels the reservation.
     * This operation is idempotent - cancelling an already cancelled reservation
     * has no effect.
     * 
     * @param requestingUserId the ID of the user requesting cancellation
     * @throws ReservationOwnershipException if a different user attempts to cancel
     * @throws ReservationStatusException    if the reservation has already expired
     */
    public void cancel(UserId requestingUserId) {
        if (!this.userId.equals(requestingUserId)) {
            throw new ReservationOwnershipException(
                    "user " + requestingUserId.value() + " is not the owner of reservation "
                            + this.reservationId.value());
        }

        if (this.status == ReservationStatus.CANCELLED)
            return;

        if (this.status == ReservationStatus.EXPIRED) {
            throw new ReservationStatusException("cannot cancel expired reservation");
        }

        this.status = ReservationStatus.CANCELLED;
    }

    /**
     * Evaluates if the reservation has exceeded its payment window.
     * If the current time is past the expiration limit, transitions the state to
     * EXPIRED.
     * This operation is safe to be called multiple times (e.g., by scheduled cron
     * jobs).
     * 
     * @param currentTime the time of evaluation, injected via command to ensure
     *                    determinism
     */
    public void expire(Instant currentTime) {
        if (this.status != ReservationStatus.PENDING_PAYMENT)
            return;

        if (!currentTime.isBefore(this.expiredAt)) {
            this.status = ReservationStatus.EXPIRED;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;

        Reservation that = (Reservation) o;
        return reservationId != null && reservationId.equals(that.reservationId);
    }

    @Override
    public int hashCode() {
        return reservationId != null ? reservationId.hashCode() : 0;
    }
}
