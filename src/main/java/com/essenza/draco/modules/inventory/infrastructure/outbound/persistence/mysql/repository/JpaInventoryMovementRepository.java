package com.essenza.draco.modules.inventory.infrastructure.outbound.persistence.mysql.repository;

import com.essenza.draco.modules.inventory.infrastructure.outbound.persistence.mysql.entity.InventoryMovementEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaInventoryMovementRepository extends JpaRepository<InventoryMovementEntity, Long> {
}
