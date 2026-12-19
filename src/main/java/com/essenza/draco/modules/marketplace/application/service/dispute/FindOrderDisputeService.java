package com.essenza.draco.modules.marketplace.application.service.dispute;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.dto.DisputeDtos.OrderDisputeDto;
import com.essenza.draco.modules.marketplace.application.input.dispute.FindOrderDisputeUseCase;

/** Último reclamo de una orden, si tiene. */
@Service
public class FindOrderDisputeService implements FindOrderDisputeUseCase {

    private final DisputeSupport support;

    public FindOrderDisputeService(DisputeSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<OrderDisputeDto> ofOrder(long orderId) {
        return support.store.latestForOrder(support.view().companyId(), orderId);
    }
}
