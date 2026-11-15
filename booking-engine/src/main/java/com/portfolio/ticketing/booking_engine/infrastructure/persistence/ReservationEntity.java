package com.portfolio.ticketing.booking_engine.infrastructure.persistence;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.portfolio.ticketing.booking_engine.domain.reservation.ReservationStatus;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;

@Entity
@Table(name = "reservations")
@Getter
@EntityListeners(AuditingEntityListener.class)
public class ReservationEntity {

    @Id
    private UUID id;
    private UUID userId;
    private UUID eventId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "reservations_seats", joinColumns = @JoinColumn(name = "reservation_id"))
    @Column(name = "seat_id")
    private Set<UUID> seatIds;

    private Instant expiredAt;

    @CreatedDate
    @Column(updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    @Enumerated(EnumType.STRING)
    private ReservationStatus status;

    @Version
    private Long version;

    protected ReservationEntity() {
    }

    public ReservationEntity(UUID id, UUID userId, UUID eventId, Set<UUID> seatIds, Instant expiredAt,
            ReservationStatus status, Long version) {
        this.id = id;
        this.userId = userId;
        this.eventId = eventId;
        this.seatIds = seatIds;
        this.expiredAt = expiredAt;
        this.status = status;
        this.version = version;
    }

    public UUID getId() {
        return this.id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof ReservationEntity))
            return false;

        ReservationEntity that = (ReservationEntity) o;
        return id != null && id.equals(that.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
