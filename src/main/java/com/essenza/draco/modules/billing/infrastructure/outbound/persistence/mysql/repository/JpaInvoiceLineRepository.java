package com.essenza.draco.modules.billing.infrastructure.outbound.persistence.mysql.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.essenza.draco.modules.billing.infrastructure.outbound.persistence.mysql.entity.InvoiceLineEntity;

public interface JpaInvoiceLineRepository extends JpaRepository<InvoiceLineEntity, Long> {

    List<InvoiceLineEntity> findByInvoiceIdOrderByPositionAsc(Long invoiceId);

    List<InvoiceLineEntity> findByInvoiceIdInOrderByInvoiceIdAscPositionAsc(Collection<Long> invoiceIds);
}
