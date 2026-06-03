package com.sotatek.warehouse.infrastructure.persistence.repository;

import com.sotatek.warehouse.infrastructure.persistence.entity.InventoryEntity;
import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JpaInventoryRepository extends JpaRepository<InventoryEntity, String> {

    /**
     * Pessimistic write lock — Postgres translates this to SELECT ... FOR UPDATE.
     * ORDER BY sku gives us a deterministic lock acquisition order, eliminating
     * cross-request deadlocks when two requests touch overlapping SKU sets.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "5000"))
    @Query("SELECT i FROM InventoryEntity i WHERE i.sku IN :skus ORDER BY i.sku ASC")
    List<InventoryEntity> lockBySkus(@Param("skus") List<String> skus);
}
