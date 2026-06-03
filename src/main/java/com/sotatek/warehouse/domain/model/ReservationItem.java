package com.sotatek.warehouse.domain.model;

import java.util.Objects;

/**
 * Domain entity: a single line item inside a Reservation.
 */
public class ReservationItem {

    private final String sku;
    private final int quantity;

    public ReservationItem(String sku, int quantity) {
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("sku must not be blank");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be > 0");
        }
        this.sku = sku;
        this.quantity = quantity;
    }

    public String getSku() { return sku; }
    public int getQuantity() { return quantity; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ReservationItem that)) return false;
        return quantity == that.quantity && Objects.equals(sku, that.sku);
    }

    @Override
    public int hashCode() { return Objects.hash(sku, quantity); }
}
