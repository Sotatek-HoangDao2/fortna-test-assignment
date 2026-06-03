package com.sotatek.warehouse.integration;

import com.sotatek.warehouse.application.service.ReservationService;
import com.sotatek.warehouse.domain.exception.InsufficientStockException;
import com.sotatek.warehouse.domain.model.Inventory;
import com.sotatek.warehouse.domain.model.Reservation;
import com.sotatek.warehouse.domain.model.ReservationItem;
import com.sotatek.warehouse.infrastructure.persistence.repository.JpaInventoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
class ReservationConcurrencyIT {

    @Container
    static final PostgreSQLContainer<?> POSTGRES =
        new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("warehouse")
            .withUsername("warehouse")
            .withPassword("warehouse");

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url",      POSTGRES::getJdbcUrl);
        r.add("spring.datasource.username", POSTGRES::getUsername);
        r.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired ReservationService reservationService;
    @Autowired JpaInventoryRepository jpaInventory;

    @BeforeEach
    void resetStock() {
        var inv = jpaInventory.findById("A100").orElseThrow();
        inv.setTotalStock(100);
        inv.setAvailableStock(100);
        inv.setReservedStock(0);
        jpaInventory.save(inv);
    }

    @Test
    void two_concurrent_reservations_cannot_oversell() throws Exception {
        // total available = 100; each request wants 70 => exactly one must win.
        int requests = 2;
        int qtyPerRequest = 70;

        ExecutorService pool = Executors.newFixedThreadPool(requests);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger ok = new AtomicInteger();
        AtomicInteger rejected = new AtomicInteger();

        List<Future<Void>> futures = new java.util.ArrayList<>();
        for (int i = 0; i < requests; i++) {
            final String orderId = "ORD-" + i;
            futures.add(pool.submit(() -> {
                start.await();
                try {
                    Reservation r = reservationService.reserve(
                        orderId, List.of(new ReservationItem("A100", qtyPerRequest)));
                    assertThat(r).isNotNull();
                    ok.incrementAndGet();
                } catch (InsufficientStockException e) {
                    rejected.incrementAndGet();
                }
                return null;
            }));
        }
        start.countDown();
        for (Future<Void> f : futures) f.get(30, TimeUnit.SECONDS);
        pool.shutdown();

        assertThat(ok.get()).isEqualTo(1);
        assertThat(rejected.get()).isEqualTo(1);

        Inventory after = jpaInventory.findById("A100")
            .map(e -> new Inventory(e.getSku(), e.getTotalStock(),
                e.getAvailableStock(), e.getReservedStock(), e.getVersion()))
            .orElseThrow();
        assertThat(after.getAvailableStock()).isEqualTo(30);
        assertThat(after.getReservedStock()).isEqualTo(70);
        assertThat(after.getTotalStock()).isEqualTo(100);
    }
}
