package com.essenza.draco.modules.inventory.application.input.purchase;

import com.essenza.draco.modules.inventory.domain.dto.purchase.PurchaseOrderDtos.SuggestionsDto;

public interface SuggestPurchaseOrdersUseCase {
    SuggestionsDto suggestions(Long warehouseId);
}
