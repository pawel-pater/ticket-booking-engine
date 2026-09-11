package com.portfolio.ticketing.booking_engine.infrastructure.persistence;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.portfolio.ticketing.booking_engine.application.query.ReservationQueryService;
import com.portfolio.ticketing.booking_engine.application.query.dto.EventSeatDetailsResponse;
import com.portfolio.ticketing.booking_engine.application.query.dto.ReservationDetailsResponse;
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

        return new ReservationDetailsResponse(reservationEntity.getId().toString(), reservationEntity.getEventId(),
                seatDetails,
                reservationEntity.getStatus(), reservationEntity.getCreatedAt(), reservationEntity.getUpdatedAt(),
                reservationEntity.getExpiredAt());
    }
}
