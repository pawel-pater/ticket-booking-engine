package com.portfolio.ticketing.booking_engine.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import com.portfolio.ticketing.booking_engine.domain.exception.EventSeatAlreadyLockedException;

public class EventSeatTest {

    @Test
    void shouldReserveAvailableSeat() {
        EventSeat seat = EventSeat.create("event-id-1", "A5");
        String reservationId = "reservation-id";

        seat.lockFor(reservationId);

        assertThat(seat.getStatus()).isEqualTo(EventSeatStatus.LOCKED);
        assertThat(seat.getLockedByReservationId()).isEqualTo(reservationId);
    }

    @Test
    void shouldThrowExceptionWhenReservingAlreadyLockedSeat() {
        EventSeat seat = EventSeat.create("event-id-1", "A5");

        String reservationId = "reservation-id";
        seat.lockFor(reservationId);

        String secondReservationId = "reservation-id-2";

        assertThatThrownBy(() -> seat.lockFor(secondReservationId)).isInstanceOf(EventSeatAlreadyLockedException.class)
                .hasMessage("seat " + seat.getSeatId() + " is already locked!");
    }
}
