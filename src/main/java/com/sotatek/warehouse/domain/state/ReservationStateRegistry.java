package com.sotatek.warehouse.domain.state;

import com.sotatek.warehouse.domain.model.ReservationStatus;

import java.util.Map;

/**
 * Lookup table mapping a {@link ReservationStatus} value to its
 * {@link ReservationState} behaviour object. Kept stateless so a single
 * shared instance per state is enough.
 */
public final class ReservationStateRegistry {

    private static final Map<ReservationStatus, ReservationState> STATES = Map.of(
        ReservationStatus.PENDING,   new PendingState(),
        ReservationStatus.CONFIRMED, new ConfirmedState(),
        ReservationStatus.CANCELLED, new CancelledState()
    );

    private ReservationStateRegistry() {}

    public static ReservationState of(ReservationStatus status) {
        ReservationState state = STATES.get(status);
        if (state == null) {
            throw new IllegalStateException("No state registered for " + status);
        }
        return state;
    }
}
