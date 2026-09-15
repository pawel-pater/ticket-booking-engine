package com.portfolio.ticketing.booking_engine.infrastructure.persistence;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.portfolio.ticketing.booking_engine.application.query.ReservationQueryService;
import com.portfolio.ticketing.booking_engine.application.query.dto.EventSeatDetailsResponse;
import com.portfolio.ticketing.booking_engine.application.query.dto.GetReservationsQuery;
import com.portfolio.ticketing.booking_engine.application.query.dto.PageResponse;
import com.portfolio.ticketing.booking_engine.application.query.dto.ReservationDetailsResponse;
import com.portfolio.ticketing.booking_engine.application.query.dto.ReservationSummaryResponse;
import com.portfolio.ticketing.booking_engine.domain.exception.EventSeatNotFoundException;
import com.portfolio.ticketing.booking_engine.domain.exception.ReservationNotFoundException;
import com.portfolio.ticketing.booking_engine.domain.exception.ReservationOwnershipException;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JpaReservationQueryService implements ReservationQueryService {
    private final SpringDataReservationRepository reservationEntityRepository;
    private final SpringDataEventSeatRepository seatEntityRepository;

    @Override
    @Transactional(readOnly = true)
    public ReservationDetailsResponse getReservationDetails(@NonNull String reservationId, String userId) {
        var reservationEntity = reservationEntityRepository.findById(reservationId)
                .orElseThrow(() -> new ReservationNotFoundException("reservation not found"));

        if (!reservationEntity.getUserId().equals(userId)) {
            throw new ReservationOwnershipException("reservation not found for this user");
        }

        var foundSeats = seatEntityRepository.findAllById(reservationEntity.getSeatIds());

        if (foundSeats.size() != reservationEntity.getSeatIds().size()) {
            throw new EventSeatNotFoundException("seat not found");
        }

        List<EventSeatDetailsResponse> seatDetails = foundSeats.stream()
                .map(seat -> new EventSeatDetailsResponse(
                        seat.getId(),
                        seat.getEventId(),
                        seat.getSeatNumber(),
                        seat.getStatus()))
                .toList();

        return new ReservationDetailsResponse(reservationEntity.getId().toString(),
                reservationEntity.getEventId(),
                seatDetails,
                reservationEntity.getStatus(), reservationEntity.getCreatedAt(),
                reservationEntity.getUpdatedAt(),
                reservationEntity.getExpiredAt());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ReservationSummaryResponse> getReservations(GetReservationsQuery query) {
        PageRequest pageRequest = PageRequest.of(query.page(), query.size(),
                Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<ReservationEntity> reservationEntities = reservationEntityRepository.findAllByUserIdAndDateRange(
                query.userId(),
                query.dateFrom(),
                query.dateTo(),
                pageRequest);

        List<ReservationSummaryResponse> reservationSummaries = reservationEntities.stream()
                .map(reservation -> new ReservationSummaryResponse(
                        reservation.getId().toString(),
                        reservation.getEventId(),
                        reservation.getStatus(),
                        reservation.getSeatIds().size(),
                        reservation.getCreatedAt(),
                        reservation.getUpdatedAt(),
                        reservation.getExpiredAt()))
                .toList();

        return new PageResponse<>(
                reservationSummaries,
                reservationEntities.getNumber(),
                reservationEntities.getSize(),
                reservationEntities.getTotalElements(),
                reservationEntities.getTotalPages(),
                reservationEntities.isLast());
    }
}
