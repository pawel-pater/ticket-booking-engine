package com.portfolio.ticketing.booking_engine.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import com.portfolio.ticketing.booking_engine.domain.exception.EventSeatAlreadyLockedException;

public class EventSeatTest {

    @Test
    void shouldReserveAvailableSeat() {
        EventSeat seat = new EventSeat("seat-id-1", "event-id-1", EventSeatStatus.AVAILABLE);
        String reservationId = "reservation-id";

        seat.lockFor(reservationId);

        assertThat(seat.getStatus()).isEqualTo(EventSeatStatus.LOCKED);
        assertThat(seat.getLockedByReservationId()).isEqualTo(reservationId);
    }

    @Test
    void shouldThrowExceptionWhenReservingAlreadyLockedSeat() {
        EventSeat seat = new EventSeat("seat-id-1", "event-id-1", EventSeatStatus.LOCKED);
        String reservationId = "reservation-id";

        assertThatThrownBy(() -> seat.lockFor(reservationId)).isInstanceOf(EventSeatAlreadyLockedException.class)
                .hasMessage("seat seat-id-1 is already locked!");
    }
}
