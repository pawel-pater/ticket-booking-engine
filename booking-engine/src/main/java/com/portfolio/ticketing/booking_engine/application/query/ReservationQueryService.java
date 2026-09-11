package com.portfolio.ticketing.booking_engine.application.query;

import com.portfolio.ticketing.booking_engine.application.query.dto.ReservationDetailsResponse;

public interface ReservationQueryService {
    ReservationDetailsResponse getReservationDetails(String reservationId, String userId);
}
