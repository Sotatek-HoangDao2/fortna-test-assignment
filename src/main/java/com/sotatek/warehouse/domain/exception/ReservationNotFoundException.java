package com.sotatek.warehouse.domain.exception;

public class ReservationNotFoundException extends DomainException {
    public ReservationNotFoundException(String id) {
        super("RESERVATION_NOT_FOUND", "Reservation " + id + " not found");
    }
}
