package com.essenza.draco.modules.recommendations.infrastructure.outbound.persistence.mysql.repository;

import com.essenza.draco.modules.recommendations.infrastructure.outbound.persistence.mysql.entity.ProductRecommendationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaProductRecommendationRepository extends JpaRepository<ProductRecommendationEntity, Long> {
}
