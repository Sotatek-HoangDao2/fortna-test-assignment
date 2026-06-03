package com.sotatek.warehouse.domain.state;

import com.sotatek.warehouse.domain.exception.InvalidStateTransitionException;
import com.sotatek.warehouse.domain.model.Reservation;
import com.sotatek.warehouse.domain.model.ReservationStatus;

public class ConfirmedState implements ReservationState {
    @Override
    public ReservationStatus confirm(Reservation reservation) {
        throw new InvalidStateTransitionException(ReservationStatus.CONFIRMED, "confirm");
    }
    @Override
    public ReservationStatus cancel(Reservation reservation) {
        throw new InvalidStateTransitionException(ReservationStatus.CONFIRMED, "cancel");
    }
}
