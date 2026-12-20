package com.essenza.draco.modules.devolution.infrastructure.outbound.persistence.mysql.repository;

import com.essenza.draco.modules.devolution.infrastructure.outbound.persistence.mysql.entity.MotiveDevolutionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JpaMotiveDevolutionRepository extends JpaRepository<MotiveDevolutionEntity, Long> {
    Optional<MotiveDevolutionEntity> findByName(String name);
}
