package com.sotatek.warehouse.interfaces.rest.dto;

import com.sotatek.warehouse.domain.model.Reservation;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ReservationResponse(
    UUID id,
    String orderId,
    String status,
    Instant createdAt,
    List<Line> items
) {
    public record Line(String sku, int quantity) {}

    public static ReservationResponse from(Reservation r) {
        return new ReservationResponse(
            r.getId(),
            r.getOrderId(),
            r.getStatus().name(),
            r.getCreatedAt(),
            r.getItems().stream().map(i -> new Line(i.getSku(), i.getQuantity())).toList()
        );
    }
}
