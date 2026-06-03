package com.sotatek.warehouse.application.service;

import com.sotatek.warehouse.application.port.out.InventoryRepositoryPort;
import com.sotatek.warehouse.application.port.out.ReservationRepositoryPort;
import com.sotatek.warehouse.domain.exception.InsufficientStockException;
import com.sotatek.warehouse.domain.exception.InvalidStateTransitionException;
import com.sotatek.warehouse.domain.exception.ReservationNotFoundException;
import com.sotatek.warehouse.domain.factory.ReservationFactory;
import com.sotatek.warehouse.domain.model.Inventory;
import com.sotatek.warehouse.domain.model.Reservation;
import com.sotatek.warehouse.domain.model.ReservationItem;
import com.sotatek.warehouse.domain.model.ReservationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

/**
 * Pure Mockito unit tests for {@link ReservationService}.
 * No Spring context is loaded — repositories are mocked.
 */
@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock InventoryRepositoryPort inventories;
    @Mock ReservationRepositoryPort reservations;

    private ReservationService service;

    @BeforeEach
    void setUp() {
        Clock fixed = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);
        service = new ReservationService(reservations, inventories, new ReservationFactory(fixed));
    }

    @Test
    void reserve_succeeds_when_stock_is_sufficient() {
        when(inventories.lockBySkus(List.of("A100")))
            .thenReturn(List.of(new Inventory("A100", 100, 100, 0, 0)));
        when(reservations.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Reservation r = service.reserve("ORD-1", List.of(new ReservationItem("A100", 30)));

        assertThat(r.getStatus()).isEqualTo(ReservationStatus.PENDING);
        assertThat(r.getItems()).hasSize(1);

        ArgumentCaptor<Inventory> savedInv = ArgumentCaptor.forClass(Inventory.class);
        verify(inventories).save(savedInv.capture());
        assertThat(savedInv.getValue().getAvailableStock()).isEqualTo(70);
        assertThat(savedInv.getValue().getReservedStock()).isEqualTo(30);
    }

    @Test
    void reserve_rejects_when_stock_is_insufficient() {
        when(inventories.lockBySkus(List.of("A100")))
            .thenReturn(List.of(new Inventory("A100", 100, 20, 80, 0)));

        assertThatThrownBy(() -> service.reserve("ORD-1",
                List.of(new ReservationItem("A100", 50))))
            .isInstanceOf(InsufficientStockException.class)
            .hasMessageContaining("only 20");

        verify(inventories, never()).save(any());
        verify(reservations, never()).save(any());
    }

    @Test
    void reserve_rolls_back_first_item_if_second_item_is_short() {
        // skus are locked in ASC order: A100 then B200
        when(inventories.lockBySkus(List.of("A100", "B200")))
            .thenReturn(List.of(
                new Inventory("A100", 100, 100, 0, 0),
                new Inventory("B200",  50,   2, 48, 0)));

        assertThatThrownBy(() -> service.reserve("ORD-1", List.of(
                new ReservationItem("A100", 5),
                new ReservationItem("B200", 5))))
            .isInstanceOf(InsufficientStockException.class);

        // Reservation never persisted — outer @Transactional rolls back inventory writes.
        verify(reservations, never()).save(any());
    }

    @Test
    void confirm_throws_when_reservation_not_found() {
        UUID id = UUID.randomUUID();
        when(reservations.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.confirm(id))
            .isInstanceOf(ReservationNotFoundException.class);
    }

    @Test
    void cancel_returns_stock_for_pending_reservation() {
        UUID id = UUID.randomUUID();
        Reservation pending = new Reservation(id, "ORD-1",
            List.of(new ReservationItem("A100", 10)),
            ReservationStatus.PENDING, Instant.now());

        when(reservations.findById(id)).thenReturn(Optional.of(pending));
        when(inventories.lockBySkus(List.of("A100")))
            .thenReturn(List.of(new Inventory("A100", 100, 90, 10, 0)));
        when(reservations.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Reservation result = service.cancel(id);

        assertThat(result.getStatus()).isEqualTo(ReservationStatus.CANCELLED);

        ArgumentCaptor<Inventory> saved = ArgumentCaptor.forClass(Inventory.class);
        verify(inventories).save(saved.capture());
        assertThat(saved.getValue().getAvailableStock()).isEqualTo(100);
        assertThat(saved.getValue().getReservedStock()).isEqualTo(0);
    }

    @Test
    void cannot_cancel_a_confirmed_reservation() {
        UUID id = UUID.randomUUID();
        Reservation confirmed = new Reservation(id, "ORD-1",
            List.of(new ReservationItem("A100", 10)),
            ReservationStatus.CONFIRMED, Instant.now());

        when(reservations.findById(id)).thenReturn(Optional.of(confirmed));
        when(inventories.lockBySkus(anyList()))
            .thenReturn(List.of(new Inventory("A100", 100, 90, 10, 0)));

        assertThatThrownBy(() -> service.cancel(id))
            .isInstanceOf(InvalidStateTransitionException.class);
    }

    @Test
    void confirm_moves_reserved_stock_out_of_inventory() {
        UUID id = UUID.randomUUID();
        Reservation pending = new Reservation(id, "ORD-1",
            List.of(new ReservationItem("A100", 10)),
            ReservationStatus.PENDING, Instant.now());

        when(reservations.findById(id)).thenReturn(Optional.of(pending));
        when(inventories.lockBySkus(List.of("A100")))
            .thenReturn(List.of(new Inventory("A100", 100, 90, 10, 0)));
        when(reservations.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Reservation result = service.confirm(id);

        assertThat(result.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);
        ArgumentCaptor<Inventory> saved = ArgumentCaptor.forClass(Inventory.class);
        verify(inventories).save(saved.capture());
        assertThat(saved.getValue().getTotalStock()).isEqualTo(90);
        assertThat(saved.getValue().getReservedStock()).isEqualTo(0);
        assertThat(saved.getValue().getAvailableStock()).isEqualTo(90);
    }
}
