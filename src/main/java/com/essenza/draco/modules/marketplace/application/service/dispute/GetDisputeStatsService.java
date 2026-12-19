package com.essenza.draco.modules.marketplace.application.service.dispute;

import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.dto.DisputeDtos.DisputeStatsDto;
import com.essenza.draco.modules.marketplace.application.input.dispute.GetDisputeStatsUseCase;

/** Totales de reclamos de la empresa. */
@Service
public class GetDisputeStatsService implements GetDisputeStatsUseCase {

    private final DisputeSupport support;

    public GetDisputeStatsService(DisputeSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public DisputeStatsDto stats() {
        return support.store.stats(support.view().companyId(), LocalDate.now(support.clock));
    }
}
