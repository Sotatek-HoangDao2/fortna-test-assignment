package com.sotatek.warehouse.domain.state;

import com.sotatek.warehouse.domain.model.Reservation;
import com.sotatek.warehouse.domain.model.ReservationStatus;

public class PendingState implements ReservationState {
    @Override
    public ReservationStatus confirm(Reservation reservation) {
        return ReservationStatus.CONFIRMED;
    }
    @Override
    public ReservationStatus cancel(Reservation reservation) {
        return ReservationStatus.CANCELLED;
    }
}
