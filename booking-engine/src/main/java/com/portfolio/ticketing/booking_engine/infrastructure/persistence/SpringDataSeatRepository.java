package com.portfolio.ticketing.booking_engine.infrastructure.persistence;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SpringDataSeatRepository extends JpaRepository<SeatEntity, UUID> {
    boolean existsByEventId(UUID eventId);
}
