package com.portfolio.ticketing.events.infrastructure.persistence;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.portfolio.ticketing.events.domain.event.EventStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;

@Entity
@Table(name = "events")
@Getter
@EntityListeners(AuditingEntityListener.class)
public class EventEntity {

    @Id
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventStatus status;

    @Column(nullable = false)
    private Instant eventDate;

    @Column(length = 255, nullable = false)
    private String name;

    @Column(length = 255, nullable = false)
    private String location;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;
    private long totalSeatsCount;

    @CreatedDate
    @Column(updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    @Version
    private Long version;

    protected EventEntity() {
    };

    public EventEntity(UUID id, EventStatus status, Instant eventDate, String name, String description, String location,
            long totalSeatsCount,
            Long version) {
        this.id = id;
        this.status = status;
        this.eventDate = eventDate;
        this.name = name;
        this.description = description;
        this.location = location;
        this.totalSeatsCount = totalSeatsCount;
        this.version = version;
    }

    public UUID getId() {
        return this.id;
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof EventEntity)) {
            return false;
        }

        EventEntity that = (EventEntity) o;
        return id != null && id.equals(that.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
