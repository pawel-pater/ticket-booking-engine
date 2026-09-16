package com.portfolio.ticketing.booking_engine.infrastructure.persistence;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
interface SpringDataReservationRepository extends JpaRepository<ReservationEntity, UUID> {
    @Query("""
                SELECT r
                FROM ReservationEntity r
                WHERE r.userId = :userId
                  AND (:dateFrom IS NULL OR r.createdAt >= :dateFrom)
                  AND (:dateTo IS NULL OR r.createdAt <= :dateTo)
            """)
    Page<ReservationEntity> findAllByUserIdAndDateRange(
            @Param("userId") UUID userId,
            @Param("dateFrom") Instant dateFrom,
            @Param("dateTo") Instant dateTo,
            Pageable pageable);
}
