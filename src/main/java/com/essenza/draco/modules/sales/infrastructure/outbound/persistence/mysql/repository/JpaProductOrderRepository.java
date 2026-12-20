package com.essenza.draco.modules.sales.infrastructure.outbound.persistence.mysql.repository;

import com.essenza.draco.modules.sales.infrastructure.outbound.persistence.mysql.entity.ProductOrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JpaProductOrderRepository extends JpaRepository<ProductOrderEntity, Long> {

    List<ProductOrderEntity> findByOrderIdIn(List<Long> orderIds);

    List<ProductOrderEntity> findByOrderIdOrderByIdAsc(Long orderId);
}
