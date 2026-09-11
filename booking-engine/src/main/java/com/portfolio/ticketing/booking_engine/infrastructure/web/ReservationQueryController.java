package com.portfolio.ticketing.booking_engine.infrastructure.web;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.portfolio.ticketing.booking_engine.application.query.ReservationQueryService;
import com.portfolio.ticketing.booking_engine.application.query.dto.ReservationDetailsResponse;

@RestController
@RequestMapping("/api/v1/reservations")
public class ReservationQueryController {
    private final ReservationQueryService reservationQueryService;

    public ReservationQueryController(ReservationQueryService reservationQueryService) {
        this.reservationQueryService = reservationQueryService;
    }

    @GetMapping("/{id}")
    public ReservationDetailsResponse getReservationDetails(@PathVariable String id, @AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();

        return reservationQueryService.getReservationDetails(id, userId);
    }
}
