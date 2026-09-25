package com.portfolio.ticketing.events.infrastructure.persistence;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SpringDataEventRepository extends JpaRepository<EventEntity, UUID> {

}
