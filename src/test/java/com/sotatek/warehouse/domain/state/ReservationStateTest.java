package com.sotatek.warehouse.domain.state;

import com.sotatek.warehouse.domain.exception.InvalidStateTransitionException;
import com.sotatek.warehouse.domain.model.Reservation;
import com.sotatek.warehouse.domain.model.ReservationItem;
import com.sotatek.warehouse.domain.model.ReservationStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReservationStateTest {

    private Reservation reservation(ReservationStatus status) {
        return new Reservation(UUID.randomUUID(), "ORD-1",
            List.of(new ReservationItem("A100", 1)), status, Instant.now());
    }

    @Test
    void pending_can_be_confirmed() {
        Reservation r = reservation(ReservationStatus.PENDING);
        r.confirm();
        assertThat(r.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);
    }

    @Test
    void pending_can_be_cancelled() {
        Reservation r = reservation(ReservationStatus.PENDING);
        r.cancel();
        assertThat(r.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
    }

    @Test
    void confirmed_cannot_be_cancelled() {
        Reservation r = reservation(ReservationStatus.CONFIRMED);
        assertThatThrownBy(r::cancel).isInstanceOf(InvalidStateTransitionException.class);
    }

    @Test
    void confirmed_cannot_be_confirmed_again() {
        Reservation r = reservation(ReservationStatus.CONFIRMED);
        assertThatThrownBy(r::confirm).isInstanceOf(InvalidStateTransitionException.class);
    }

    @Test
    void cancelled_cannot_transition() {
        Reservation r = reservation(ReservationStatus.CANCELLED);
        assertThatThrownBy(r::confirm).isInstanceOf(InvalidStateTransitionException.class);
        assertThatThrownBy(r::cancel).isInstanceOf(InvalidStateTransitionException.class);
    }
}
