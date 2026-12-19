package com.essenza.draco.modules.marketplace.application.service.consignment;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.dto.ConsignmentDtos.StockStatsDto;
import com.essenza.draco.modules.marketplace.application.input.consignment.GetConsignmentStatsUseCase;

/** Totales de la consignación de la empresa. */
@Service
public class GetConsignmentStatsService implements GetConsignmentStatsUseCase {

    private final ConsignmentSupport support;

    public GetConsignmentStatsService(ConsignmentSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public StockStatsDto stats() {
        return support.store.stats(support.view().companyId());
    }
}
