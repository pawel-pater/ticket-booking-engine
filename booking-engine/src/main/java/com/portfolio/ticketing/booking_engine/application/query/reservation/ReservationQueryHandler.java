package com.portfolio.ticketing.booking_engine.application.query.reservation;


import com.portfolio.ticketing.booking_engine.application.port.EventBookingPort;
import com.portfolio.ticketing.booking_engine.application.query.reservation.dto.ReservationFlatDto;
import com.portfolio.ticketing.booking_engine.application.query.reservation.dto.ReservationQueryFilterDto;
import com.portfolio.ticketing.booking_engine.application.query.reservation.dto.ReservationQueryResponseDto;
import com.portfolio.ticketing.booking_engine.application.query.reservation.dto.ReservationQuerySimpleResponseDto;
import com.portfolio.ticketing.booking_engine.application.query.seat.SeatQueryRepository;
import com.portfolio.ticketing.booking_engine.application.query.seat.dto.SeatQueryResponseDto;
import com.portfolio.ticketing.core.common.dto.GlobalPageRequest;
import com.portfolio.ticketing.core.common.dto.GlobalPageResponse;
import com.portfolio.ticketing.core.common.exception.ResourceNotFoundException;
import com.portfolio.ticketing.user_management.internal.exception.ForbiddenAccessException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ReservationQueryHandler {
    private final ReservationQueryRepository repository;
    private final SeatQueryRepository seatQueryRepository;
    private final EventBookingPort eventBookingPort;

    public ReservationQueryHandler(ReservationQueryRepository repository, SeatQueryRepository seatQueryRepository, EventBookingPort eventBookingPort) {
        this.repository = repository;
        this.seatQueryRepository = seatQueryRepository;
        this.eventBookingPort = eventBookingPort;
    }

    private boolean isReservationOwnedByUserId(UUID reservationId, UUID userId) {
        return repository.isReservationOwnedByUserId(reservationId, userId);
    }

    public ReservationQueryResponseDto getOne(UUID id, UUID userId) {
        boolean isOwner = isReservationOwnedByUserId(id, userId);

        if (!isOwner) {
            throw new ForbiddenAccessException();
        }

        ReservationFlatDto reservation = repository.findOneById(id).
                orElseThrow(() -> new ResourceNotFoundException("reservation", id));
        List<SeatQueryResponseDto> seats = seatQueryRepository.getSeatsByReservationId(id);

        return ReservationQueryResponseDto.combine(reservation, seats);
    }

    public GlobalPageResponse<ReservationQuerySimpleResponseDto> getMany(UUID userId, GlobalPageRequest<ReservationQueryFilterDto> appFilter) {
        Instant dateFrom = appFilter.filter().eventDateFrom();
        Instant dateTo = appFilter.filter().eventDateTo();

        ReservationQueryFilterDto enrichedFilter = appFilter.filter();
        if (dateFrom != null || dateTo != null) {
            List<UUID> eventIds = eventBookingPort.getEventIdListsByFilters(dateFrom, dateTo);

            if (eventIds.isEmpty()) {
                return new GlobalPageResponse<>(List.of(), 0, 0, appFilter.page());
            }

            enrichedFilter = enrichedFilter.withEventIds(eventIds);
        }

        appFilter = new GlobalPageRequest<>(enrichedFilter, appFilter.page(), appFilter.take());
        
        long totalElements = repository.countByFilters(appFilter.filter(), userId);

        if (totalElements == 0) {
            return new GlobalPageResponse<>(List.of(), 0, 0, appFilter.page());
        }

        List<ReservationQuerySimpleResponseDto> content = repository.findMany(appFilter.filter(), userId, appFilter.take(), appFilter.getOffset());

        int totalPages = (int) Math.ceil((double) totalElements / appFilter.take());
        return new GlobalPageResponse<>(content, totalElements, totalPages, appFilter.page());
    }
}
