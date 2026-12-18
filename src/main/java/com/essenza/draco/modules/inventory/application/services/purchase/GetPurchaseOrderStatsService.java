package com.essenza.draco.modules.inventory.application.services.purchase;

import java.time.LocalDate;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.StatsDto;
import com.essenza.draco.modules.inventory.application.input.purchase.GetPurchaseOrderStatsUseCase;
import com.essenza.draco.modules.inventory.application.output.repository.PurchaseOrderStore;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class GetPurchaseOrderStatsService implements GetPurchaseOrderStatsUseCase {
    private final PurchaseOrderStore store;
    private final PurchaseOrderSupport support;

    @Override
    public StatsDto stats() {
        return store.stats(support.view().companyId(), LocalDate.now(support.clock()));
    }
}
