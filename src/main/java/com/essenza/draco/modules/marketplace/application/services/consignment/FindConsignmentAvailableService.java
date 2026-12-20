package com.essenza.draco.modules.marketplace.application.services.consignment;

import com.essenza.draco.modules.marketplace.application.input.consignment.FindConsignmentAvailableUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.domain.consignment.ConsignmentRules.Bin;

/** Disponible para vender del vendedor y SKU: saldo de todas las bodegas menos lo reservado. */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class FindConsignmentAvailableService implements FindConsignmentAvailableUseCase {

    private final ConsignmentSupport support;

    public FindConsignmentAvailableService(ConsignmentSupport support) {
        this.support = support;
    }

    public int availableFor(long companyId, long sellerId, long skuId) {
        int onHand = support.store.lockBins(companyId, sellerId, skuId).stream().mapToInt(Bin::onHand).sum();
        return Math.max(0, onHand - support.store.activeReserved(companyId, sellerId, skuId));
    }
}
