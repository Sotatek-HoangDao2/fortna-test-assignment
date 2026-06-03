package com.sotatek.warehouse.infrastructure.persistence.adapter;

import com.sotatek.warehouse.application.port.out.ReservationRepositoryPort;
import com.sotatek.warehouse.domain.model.Reservation;
import com.sotatek.warehouse.domain.model.ReservationItem;
import com.sotatek.warehouse.infrastructure.persistence.entity.ReservationEntity;
import com.sotatek.warehouse.infrastructure.persistence.entity.ReservationItemEntity;
import com.sotatek.warehouse.infrastructure.persistence.repository.JpaReservationRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class ReservationRepositoryAdapter implements ReservationRepositoryPort {

    private final JpaReservationRepository jpa;

    public ReservationRepositoryAdapter(JpaReservationRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Reservation save(Reservation reservation) {
        ReservationEntity entity = jpa.findById(reservation.getId()).orElse(null);
        if (entity == null) {
            entity = new ReservationEntity(
                reservation.getId(),
                reservation.getOrderId(),
                reservation.getStatus(),
                reservation.getCreatedAt()
            );
            for (ReservationItem item : reservation.getItems()) {
                entity.addItem(new ReservationItemEntity(item.getSku(), item.getQuantity()));
            }
        } else {
            entity.setStatus(reservation.getStatus());
        }
        return toDomain(jpa.save(entity));
    }

    @Override
    public Optional<Reservation> findById(UUID id) {
        return jpa.findById(id).map(this::toDomain);
    }

    private Reservation toDomain(ReservationEntity e) {
        return new Reservation(
            e.getId(),
            e.getOrderId(),
            e.getItems().stream()
                .map(i -> new ReservationItem(i.getSku(), i.getQuantity()))
                .toList(),
            e.getStatus(),
            e.getCreatedAt()
        );
    }
}
