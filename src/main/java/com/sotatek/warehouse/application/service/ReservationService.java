package com.sotatek.warehouse.application.service;

import com.sotatek.warehouse.application.port.out.InventoryRepositoryPort;
import com.sotatek.warehouse.application.port.out.ReservationRepositoryPort;
import com.sotatek.warehouse.domain.exception.InsufficientStockException;
import com.sotatek.warehouse.domain.exception.ReservationNotFoundException;
import com.sotatek.warehouse.domain.exception.SkuNotFoundException;
import com.sotatek.warehouse.domain.factory.ReservationFactory;
import com.sotatek.warehouse.domain.model.Inventory;
import com.sotatek.warehouse.domain.model.Reservation;
import com.sotatek.warehouse.domain.model.ReservationItem;
import com.sotatek.warehouse.domain.model.ReservationStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Application service — orchestrates reservation use cases.
 *
 * Concurrency strategy: pessimistic row-level locking on inventory rows.
 * See {@link InventoryRepositoryPort#lockBySkus(List)}.
 * SKUs are always locked in ascending order to prevent deadlocks between
 * two requests that touch overlapping sets of SKUs.
 */
@Service
public class ReservationService {

    private final ReservationRepositoryPort reservations;
    private final InventoryRepositoryPort inventories;
    private final ReservationFactory reservationFactory;

    public ReservationService(ReservationRepositoryPort reservations,
                              InventoryRepositoryPort inventories,
                              ReservationFactory reservationFactory) {
        this.reservations = reservations;
        this.inventories = inventories;
        this.reservationFactory = reservationFactory;
    }

    @Transactional
    public Reservation reserve(String orderId, List<ReservationItem> items) {
        Reservation reservation = reservationFactory.newPending(orderId, items);

        List<String> sortedSkus = reservation.getItems().stream()
            .map(ReservationItem::getSku)
            .sorted()
            .toList();

        List<Inventory> locked = inventories.lockBySkus(sortedSkus);
        Map<String, Inventory> bySku = locked.stream()
            .collect(Collectors.toMap(Inventory::getSku, i -> i));

        // Validate every SKU exists
        for (String sku : sortedSkus) {
            if (!bySku.containsKey(sku)) {
                throw new SkuNotFoundException(sku);
            }
        }

        // Atomically reserve each line (rows are already locked)
        for (ReservationItem item : reservation.getItems()) {
            Inventory inv = bySku.get(item.getSku());
            if (inv.getAvailableStock() < item.getQuantity()) {
                throw new InsufficientStockException(
                    item.getSku(), inv.getAvailableStock(), item.getQuantity());
            }
            inv.reserve(item.getQuantity());
            inventories.save(inv);
        }

        return reservations.save(reservation);
    }

    @Transactional
    public Reservation confirm(UUID id) {
        Reservation r = reservations.findById(id)
            .orElseThrow(() -> new ReservationNotFoundException(id.toString()));

        List<String> sortedSkus = r.getItems().stream()
            .map(ReservationItem::getSku).sorted().toList();
        Map<String, Inventory> bySku = inventories.lockBySkus(sortedSkus).stream()
            .collect(Collectors.toMap(Inventory::getSku, i -> i));

        r.confirm(); // state pattern enforces PENDING -> CONFIRMED only

        for (ReservationItem item : r.getItems()) {
            Inventory inv = bySku.get(item.getSku());
            inv.confirm(item.getQuantity());
            inventories.save(inv);
        }
        return reservations.save(r);
    }

    @Transactional
    public Reservation cancel(UUID id) {
        Reservation r = reservations.findById(id)
            .orElseThrow(() -> new ReservationNotFoundException(id.toString()));

        List<String> sortedSkus = r.getItems().stream()
            .map(ReservationItem::getSku).sorted().toList();
        Map<String, Inventory> bySku = inventories.lockBySkus(sortedSkus).stream()
            .collect(Collectors.toMap(Inventory::getSku, i -> i));

        ReservationStatus before = r.getStatus();
        r.cancel(); // state pattern blocks cancelling a CONFIRMED reservation

        if (before == ReservationStatus.PENDING) {
            for (ReservationItem item : r.getItems()) {
                Inventory inv = bySku.get(item.getSku());
                inv.release(item.getQuantity());
                inventories.save(inv);
            }
        }
        return reservations.save(r);
    }

    @Transactional(readOnly = true)
    public Reservation get(UUID id) {
        return reservations.findById(id)
            .orElseThrow(() -> new ReservationNotFoundException(id.toString()));
    }
}
