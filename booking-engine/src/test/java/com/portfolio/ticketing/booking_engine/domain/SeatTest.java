package com.portfolio.ticketing.booking_engine.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationId;
import com.portfolio.ticketing.booking_engine.domain.seat.Seat;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatId;
import com.portfolio.ticketing.booking_engine.domain.seat.SeatStatus;
import com.portfolio.ticketing.booking_engine.domain.seat.exception.SeatStatusException;
import com.portfolio.ticketing.booking_engine.domain.shared.EventId;

public class SeatTest {

    @Test
    void shouldLockAvailableSeat() {
        SeatId seatId = new SeatId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        Seat seat = Seat.create(seatId, eventId);
        ReservationId reservationId = new ReservationId(UUID.randomUUID());

        seat.lockFor(reservationId);

        assertThat(seat.getStatus()).isEqualTo(SeatStatus.LOCKED);
        assertThat(seat.getLockedByReservationId()).isEqualTo(reservationId);
    }

    @Test
    void shouldThrowExceptionWhenLockingAlreadyLockedSeat() {
        SeatId seatId = new SeatId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        Seat seat = Seat.create(seatId, eventId);

        ReservationId reservationId = new ReservationId(UUID.randomUUID());
        seat.lockFor(reservationId);

        ReservationId secondReservationId = new ReservationId(UUID.randomUUID());

        assertThatThrownBy(() -> seat.lockFor(secondReservationId))
                .isInstanceOf(SeatStatusException.class)
                .hasMessage("seat " + seat.getSeatId() + " is already locked!");
    }

    @Test
    void shouldUnlockLockedEventSeat() {
        SeatId seatId = new SeatId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        ReservationId reservationId = new ReservationId(UUID.randomUUID());
        Seat seat = Seat.create(seatId, eventId);

        seat.lockFor(reservationId);
        seat.unlock(reservationId);

        assertThat(seat.getStatus()).isEqualTo(SeatStatus.AVAILABLE);
        assertThat(seat.getLockedByReservationId()).isNull();
    }

    @Test
    void shouldReturnSoldEventSeat() {
        SeatId seatId = new SeatId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        ReservationId reservationId = new ReservationId(UUID.randomUUID());
        Seat seat = Seat.create(seatId, eventId);
        seat.lockFor(reservationId);
        seat.sold(reservationId);

        seat.returnSeat(reservationId);

        assertThat(seat.getStatus()).isEqualTo(SeatStatus.AVAILABLE);
        assertThat(seat.getLockedByReservationId()).isNull();
    }

    @Test
    void shouldDoNothingWhenUnlockingAlreadyAvailableSeat() {
        SeatId seatId = new SeatId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        Seat seat = Seat.create(seatId, eventId);
        ReservationId reservationId = new ReservationId(UUID.randomUUID());

        seat.unlock(reservationId);

        assertThat(seat.getStatus()).isEqualTo(SeatStatus.AVAILABLE);
    }

    @Test
    void shouldThrowExceptionWhenUnlockingSoldSeat() {
        SeatId seatId = new SeatId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        ReservationId reservationId = new ReservationId(UUID.randomUUID());
        Seat seat = Seat.create(seatId, eventId);
        seat.lockFor(reservationId);
        seat.sold(reservationId);

        assertThatThrownBy(() -> seat.unlock(reservationId))
                .isInstanceOf(SeatStatusException.class)
                .hasMessage("cannot unlock a sold event seat");
    }

    @Test
    void shouldThrowExceptionWhenSellingAvailableSeat() {
        SeatId seatId = new SeatId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        Seat seat = Seat.create(seatId, eventId);
        ReservationId reservationId = new ReservationId(UUID.randomUUID());

        assertThatThrownBy(() -> seat.sold(reservationId))
                .isInstanceOf(SeatStatusException.class)
                .hasMessage("cannot sell event seat which is not locked");

        assertThat(seat.getStatus()).isEqualTo(SeatStatus.AVAILABLE);
        assertThat(seat.getLockedByReservationId()).isNull();
    }

    @Test
    void shouldThrowSeatStatusExceptionIfSeatIsAlreadySold() {
        SeatId seatId = new SeatId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        ReservationId reservationId = new ReservationId(UUID.randomUUID());
        Seat seat = Seat.create(seatId, eventId);
        seat.lockFor(reservationId);
        seat.sold(reservationId);

        assertThatThrownBy(() -> seat.sold(reservationId))
                .isInstanceOf(SeatStatusException.class)
                .hasMessage("cannot sell event seat which is already sold");
    }

    @Test
    void shouldSellEventSeat() {
        SeatId seatId = new SeatId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        ReservationId reservationId = new ReservationId(UUID.randomUUID());
        Seat seat = Seat.create(seatId, eventId);
        seat.lockFor(reservationId);
        seat.sold(reservationId);

        assertThat(seat.getStatus()).isEqualTo(SeatStatus.SOLD);
        assertThat(seat.getLockedByReservationId()).isNotNull();
    }

    @Test
    void shouldThrowExceptionWhenSellingLockedSeatWithoutReservationId() {
        Seat corruptedSeat = Seat.restore(
                new SeatId(UUID.randomUUID()),
                new EventId(UUID.randomUUID()),
                SeatStatus.LOCKED,
                null,
                0L);

        ReservationId reservationId = new ReservationId(UUID.randomUUID());

        assertThatThrownBy(() -> corruptedSeat.sold(reservationId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("cannot sell a locked seat that has no reservation ID assigned");
    }

    @Test
    void shouldThrowExceptionWhenReturningNotSoldSeat() {
        SeatId seatId = new SeatId(UUID.randomUUID());
        EventId eventId = new EventId(UUID.randomUUID());
        Seat seat = Seat.create(seatId, eventId);
        ReservationId reservationId = new ReservationId(UUID.randomUUID());

        assertThatThrownBy(() -> seat.returnSeat(reservationId))
                .isInstanceOf(SeatStatusException.class)
                .hasMessage("cannot return a seat that is not sold");
    }
}