package com.essenza.draco.modules.analytics.infrastructure.outbound.persistence.mysql.repository;

import com.essenza.draco.modules.analytics.infrastructure.outbound.persistence.mysql.entity.SalesAnalyticsRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaSalesAnalyticsRecordRepository extends JpaRepository<SalesAnalyticsRecordEntity, Long> {
}
