package com.portfolio.ticketing.booking_engine.application.query;

import com.portfolio.ticketing.booking_engine.application.query.dto.GetReservationsQuery;
import com.portfolio.ticketing.booking_engine.application.query.dto.PageResponse;
import com.portfolio.ticketing.booking_engine.application.query.dto.ReservationDetailsResponse;
import com.portfolio.ticketing.booking_engine.application.query.dto.ReservationSummaryResponse;

public interface ReservationQueryService {
    ReservationDetailsResponse getReservationDetails(String reservationId, String userId);

    PageResponse<ReservationSummaryResponse> getReservations(GetReservationsQuery query);
}
