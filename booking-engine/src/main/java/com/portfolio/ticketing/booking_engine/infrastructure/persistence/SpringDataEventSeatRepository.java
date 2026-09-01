package com.portfolio.ticketing.booking_engine.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
interface SpringDataEventSeatRepository extends JpaRepository<EventSeatEntity, String> {

}
