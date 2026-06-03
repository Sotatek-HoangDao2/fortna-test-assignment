package com.sotatek.warehouse.domain.model;

import com.sotatek.warehouse.domain.state.ReservationState;
import com.sotatek.warehouse.domain.state.ReservationStateRegistry;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Reservation aggregate root.
 *
 * State transitions (confirm/cancel) are delegated to a {@link ReservationState}
 * implementation — see {@code domain/state/*}. This is the State Pattern.
 *
 * Construction is centralized in
 * {@link com.sotatek.warehouse.domain.factory.ReservationFactory} — Factory Pattern.
 */
public class Reservation {

    private final UUID id;
    private final String orderId;
    private final List<ReservationItem> items;
    private final Instant createdAt;
    private ReservationStatus status;

    public Reservation(UUID id,
                       String orderId,
                       List<ReservationItem> items,
                       ReservationStatus status,
                       Instant createdAt) {
        this.id = id;
        this.orderId = orderId;
        this.items = List.copyOf(items);
        this.status = status;
        this.createdAt = createdAt;
    }

    public void confirm() {
        ReservationState state = ReservationStateRegistry.of(status);
        this.status = state.confirm(this);
    }

    public void cancel() {
        ReservationState state = ReservationStateRegistry.of(status);
        this.status = state.cancel(this);
    }

    public UUID getId() { return id; }
    public String getOrderId() { return orderId; }
    public List<ReservationItem> getItems() { return Collections.unmodifiableList(items); }
    public ReservationStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
