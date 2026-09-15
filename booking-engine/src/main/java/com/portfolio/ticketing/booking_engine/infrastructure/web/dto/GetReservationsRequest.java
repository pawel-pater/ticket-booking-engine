package com.portfolio.ticketing.booking_engine.infrastructure.web.dto;

import java.time.Instant;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record GetReservationsRequest(

        @Min(value = 0, message = "page number cannot be less than 0") Integer page,

        @Min(value = 1, message = "page size cannot be less than 1") @Max(value = 100, message = "page size cannot be greater than 100") Integer size,

        Instant dateFrom,

        Instant dateTo) {
    public GetReservationsRequest {
        if (page == null) {
            page = 0;
        }
        if (size == null) {
            size = 20;
        }

        if (dateFrom != null && dateTo != null && dateFrom.isAfter(dateTo)) {
            throw new IllegalArgumentException("dateFrom cannot be after dateTo");
        }
    }
}