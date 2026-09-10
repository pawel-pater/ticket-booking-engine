package com.portfolio.ticketing.booking_engine.domain;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Set;
import java.util.UUID;

import com.portfolio.ticketing.booking_engine.domain.exception.ReservationExpiredException;
import com.portfolio.ticketing.booking_engine.domain.exception.ReservationOwnershipException;
import com.portfolio.ticketing.booking_engine.domain.exception.ReservationStatusException;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Represents a reservation for event seats.
 * Change status to confirmed is allowed when payment was done before expiration
 * time (15 minutes)
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PACKAGE)
public class Reservation {
    private final String reservationId;
    private final String userId;
    private final String eventId;
    private final Set<String> eventSeatIds;
    private final Instant expiredAt;
    private ReservationStatus status;
    private Long version;

    /**
     * method for creating a first cycle of life for reservation
     * add 15 minutes to expiration time
     */
    public static Reservation create(String userId, String eventId, Set<String> eventSeatIds, Instant now) {
        String id = UUID.randomUUID().toString();
        Instant expiredAt = now.plus(15, ChronoUnit.MINUTES);

        return new Reservation(id, userId, eventId, eventSeatIds, expiredAt, ReservationStatus.PENDING_PAYMENT, null);
    }

    public static Reservation restore(String id, String userId, String eventId, Set<String> seatIds, Instant expiredAt,
            ReservationStatus status, Long version) {
        return new Reservation(id, userId, eventId, seatIds, expiredAt, status, version);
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
    public void confirm(String requestingUserId, Instant paymentTime) throws ReservationExpiredException {
        if (!this.userId.equals(requestingUserId)) {
            throw new ReservationOwnershipException(
                    "user " + requestingUserId + " is not the owner of reservation " + this.reservationId);
        }

        if (paymentTime.isAfter(this.getExpiredAt())) {
            throw new ReservationExpiredException("reservation " + this.reservationId + " expired");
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
    public void cancel(String requestingUserId) {
        if (!this.userId.equals(requestingUserId)) {
            throw new ReservationOwnershipException(
                    "user " + requestingUserId + " is not the owner of reservation " + this.reservationId);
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

        if (currentTime.isAfter(this.expiredAt)) {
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
