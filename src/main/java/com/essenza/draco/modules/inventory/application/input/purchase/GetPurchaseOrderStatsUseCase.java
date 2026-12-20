package com.essenza.draco.modules.inventory.application.input.purchase;

import com.essenza.draco.modules.inventory.domain.dto.purchase.PurchaseOrderDtos.StatsDto;

public interface GetPurchaseOrderStatsUseCase {
    StatsDto stats();
}
