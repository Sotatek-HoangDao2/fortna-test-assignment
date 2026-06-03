package com.sotatek.warehouse.infrastructure.persistence.entity;

import com.sotatek.warehouse.domain.model.ReservationStatus;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "reservations", indexes = {
    @Index(name = "idx_reservations_order_id", columnList = "order_id")
})
public class ReservationEntity {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "order_id", nullable = false, length = 64)
    private String orderId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 16)
    private ReservationStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "reservation", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<ReservationItemEntity> items = new ArrayList<>();

    protected ReservationEntity() {}

    public ReservationEntity(UUID id, String orderId, ReservationStatus status, Instant createdAt) {
        this.id = id;
        this.orderId = orderId;
        this.status = status;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public String getOrderId() { return orderId; }
    public ReservationStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public List<ReservationItemEntity> getItems() { return items; }

    public void setStatus(ReservationStatus status) { this.status = status; }

    public void addItem(ReservationItemEntity item) {
        items.add(item);
        item.setReservation(this);
    }
}
