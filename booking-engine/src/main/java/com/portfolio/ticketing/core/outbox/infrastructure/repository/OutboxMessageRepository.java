package com.portfolio.ticketing.core.outbox.infrastructure.repository;

import com.portfolio.ticketing.core.outbox.infrastructure.entity.OutboxMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OutboxMessageRepository extends JpaRepository<OutboxMessage, UUID> {

    @Query(value = """
        SELECT * FROM outbox_messages 
        WHERE processed_at IS NULL 
        ORDER BY created_at 
        LIMIT :limit 
        FOR UPDATE SKIP LOCKED
        """, nativeQuery = true)
    List<OutboxMessage> findPendingMessages(@Param("limit") int limit);
}