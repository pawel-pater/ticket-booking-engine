package com.portfolio.ticketing.booking_engine.application.query.reservation;

import com.portfolio.ticketing.booking_engine.application.query.reservation.dto.ReservationFlatDto;
import com.portfolio.ticketing.booking_engine.application.query.reservation.dto.ReservationQueryFilterDto;
import com.portfolio.ticketing.booking_engine.application.query.reservation.dto.ReservationQuerySimpleResponseDto;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReservationQueryRepository {
    boolean isReservationOwnedByUserId(UUID reservationId, UUID userId);

    Optional<ReservationFlatDto> findOneById(UUID reservationId);

    long countByFilters(ReservationQueryFilterDto appFilter, UUID userId);

    List<ReservationQuerySimpleResponseDto> findMany(ReservationQueryFilterDto filter, UUID userId, int limit, int offset);
}
