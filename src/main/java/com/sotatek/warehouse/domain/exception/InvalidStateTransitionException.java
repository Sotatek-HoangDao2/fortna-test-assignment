package com.sotatek.warehouse.domain.exception;

import com.sotatek.warehouse.domain.model.ReservationStatus;

public class InvalidStateTransitionException extends DomainException {
    public InvalidStateTransitionException(ReservationStatus from, String action) {
        super("INVALID_STATE_TRANSITION",
            "Cannot " + action + " a reservation in state " + from);
    }
}
