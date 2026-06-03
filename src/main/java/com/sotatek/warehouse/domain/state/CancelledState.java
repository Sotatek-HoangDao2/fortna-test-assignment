package com.sotatek.warehouse.domain.state;

import com.sotatek.warehouse.domain.exception.InvalidStateTransitionException;
import com.sotatek.warehouse.domain.model.Reservation;
import com.sotatek.warehouse.domain.model.ReservationStatus;

public class CancelledState implements ReservationState {
    @Override
    public ReservationStatus confirm(Reservation reservation) {
        throw new InvalidStateTransitionException(ReservationStatus.CANCELLED, "confirm");
    }
    @Override
    public ReservationStatus cancel(Reservation reservation) {
        throw new InvalidStateTransitionException(ReservationStatus.CANCELLED, "cancel");
    }
}
