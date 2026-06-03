package com.sotatek.warehouse.interfaces.rest.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record CreateReservationRequest(
    @NotBlank String orderId,
    @NotEmpty @Valid List<Line> items
) {
    public record Line(@NotBlank String sku, @Positive int quantity) {}
}
