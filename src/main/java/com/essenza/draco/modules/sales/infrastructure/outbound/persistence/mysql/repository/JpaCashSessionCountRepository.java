package com.essenza.draco.modules.sales.infrastructure.outbound.persistence.mysql.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.essenza.draco.modules.sales.infrastructure.outbound.persistence.mysql.entity.CashSessionCountEntity;

public interface JpaCashSessionCountRepository extends JpaRepository<CashSessionCountEntity, Long> {

    List<CashSessionCountEntity> findByCashSessionIdOrderByIdAsc(Long cashSessionId);
}
