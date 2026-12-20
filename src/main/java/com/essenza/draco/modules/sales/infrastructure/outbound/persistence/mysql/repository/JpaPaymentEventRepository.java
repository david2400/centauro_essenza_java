package com.essenza.draco.modules.sales.infrastructure.outbound.persistence.mysql.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.essenza.draco.modules.sales.infrastructure.outbound.persistence.mysql.entity.PaymentEventEntity;

public interface JpaPaymentEventRepository extends JpaRepository<PaymentEventEntity, Long> {

    boolean existsBySourceAndEventKey(String source, String eventKey);

    List<PaymentEventEntity> findByPaymentIdOrderByIdAsc(Long paymentId);
}
