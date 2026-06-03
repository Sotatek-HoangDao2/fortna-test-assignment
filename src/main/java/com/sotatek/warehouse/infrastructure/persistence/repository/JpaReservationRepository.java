package com.sotatek.warehouse.infrastructure.persistence.repository;

import com.sotatek.warehouse.infrastructure.persistence.entity.ReservationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaReservationRepository extends JpaRepository<ReservationEntity, UUID> {
}
