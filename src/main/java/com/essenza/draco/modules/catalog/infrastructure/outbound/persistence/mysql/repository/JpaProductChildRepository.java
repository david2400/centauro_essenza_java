package com.essenza.draco.modules.catalog.infrastructure.outbound.persistence.mysql.repository;

import com.essenza.draco.modules.catalog.infrastructure.outbound.persistence.mysql.entity.ProductChildEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface JpaProductChildRepository extends JpaRepository<ProductChildEntity, Long> {

    List<ProductChildEntity> findByProductId(Long productId);

    List<ProductChildEntity> findByProductIdIn(Collection<Long> productIds);
}
