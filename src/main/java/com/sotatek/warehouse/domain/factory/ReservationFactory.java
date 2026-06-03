package com.sotatek.warehouse.domain.factory;

import com.sotatek.warehouse.domain.model.Reservation;
import com.sotatek.warehouse.domain.model.ReservationItem;
import com.sotatek.warehouse.domain.model.ReservationStatus;

import java.time.Clock;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Factory Pattern — single entry point for creating new {@link Reservation}
 * aggregates. Encapsulates:
 *   - id generation
 *   - timestamping (via injected {@link Clock} for testability)
 *   - initial status (always PENDING)
 *   - item validation + merging of duplicate SKUs in the same request
 *
 * Service code never calls {@code new Reservation(...)} directly.
 */
public class ReservationFactory {

    private final Clock clock;

    public ReservationFactory(Clock clock) {
        this.clock = clock;
    }

    public Reservation newPending(String orderId, List<ReservationItem> rawItems) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("orderId must not be blank");
        }
        if (rawItems == null || rawItems.isEmpty()) {
            throw new IllegalArgumentException("items must not be empty");
        }
        List<ReservationItem> merged = mergeDuplicateSkus(rawItems);
        return new Reservation(
            UUID.randomUUID(),
            orderId,
            merged,
            ReservationStatus.PENDING,
            clock.instant()
        );
    }

    private List<ReservationItem> mergeDuplicateSkus(List<ReservationItem> items) {
        Map<String, Integer> totals = new HashMap<>();
        for (ReservationItem item : items) {
            totals.merge(item.getSku(), item.getQuantity(), Integer::sum);
        }
        return totals.entrySet().stream()
            .map(e -> new ReservationItem(e.getKey(), e.getValue()))
            .toList();
    }
}
