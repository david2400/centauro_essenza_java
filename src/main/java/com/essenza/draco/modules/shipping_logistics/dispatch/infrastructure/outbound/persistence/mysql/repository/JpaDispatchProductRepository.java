package com.essenza.draco.modules.shipping_logistics.dispatch.infrastructure.outbound.persistence.mysql.repository;

import com.essenza.draco.modules.shipping_logistics.dispatch.infrastructure.outbound.persistence.mysql.entity.DispatchProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaDispatchProductRepository extends JpaRepository<DispatchProductEntity, Long>, JpaSpecificationExecutor<DispatchProductEntity> {
}
