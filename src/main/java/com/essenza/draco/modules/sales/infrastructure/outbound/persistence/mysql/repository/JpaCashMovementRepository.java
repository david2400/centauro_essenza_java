package com.essenza.draco.modules.sales.infrastructure.outbound.persistence.mysql.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.essenza.draco.modules.sales.infrastructure.outbound.persistence.mysql.entity.CashMovementEntity;

public interface JpaCashMovementRepository extends JpaRepository<CashMovementEntity, Long> {

    List<CashMovementEntity> findByCashSessionIdOrderByIdAsc(Long cashSessionId);
}
