package com.essenza.draco.modules.billing.infrastructure.outbound.persistence.mysql.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.essenza.draco.modules.billing.infrastructure.outbound.persistence.mysql.entity.BillingSettingsEntity;

public interface JpaBillingSettingsRepository extends JpaRepository<BillingSettingsEntity, Long> {
}
