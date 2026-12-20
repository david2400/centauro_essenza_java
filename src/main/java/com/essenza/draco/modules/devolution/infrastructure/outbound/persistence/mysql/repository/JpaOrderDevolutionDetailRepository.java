package com.essenza.draco.modules.devolution.infrastructure.outbound.persistence.mysql.repository;

import com.essenza.draco.modules.devolution.infrastructure.outbound.persistence.mysql.entity.OrderDevolutionDetailEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaOrderDevolutionDetailRepository extends JpaRepository<OrderDevolutionDetailEntity, Long> {

    List<OrderDevolutionDetailEntity> findByOrderDevolutionIdOrderByIdAsc(Long orderDevolutionId);
}
