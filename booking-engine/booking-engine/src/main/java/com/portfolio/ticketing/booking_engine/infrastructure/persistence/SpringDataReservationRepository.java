package com.portfolio.ticketing.booking_engine.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
interface SpringDataReservationRepository extends JpaRepository<ReservationEntity, String> {
}
