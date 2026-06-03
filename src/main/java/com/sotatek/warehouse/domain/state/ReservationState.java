package com.sotatek.warehouse.domain.state;

import com.sotatek.warehouse.domain.model.Reservation;
import com.sotatek.warehouse.domain.model.ReservationStatus;

/**
 * State Pattern — each concrete implementation encodes the transition rules
 * for one {@link ReservationStatus}.
 *
 * Implementations return the NEW status after a successful transition,
 * or throw {@link com.sotatek.warehouse.domain.exception.InvalidStateTransitionException}.
 */
public interface ReservationState {
    ReservationStatus confirm(Reservation reservation);
    ReservationStatus cancel(Reservation reservation);
}
