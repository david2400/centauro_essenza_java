package com.essenza.draco.modules.inventory.application.input.purchase;

import com.essenza.draco.modules.inventory.domain.dto.purchase.PurchaseOrderDtos.OrderDetailDto;
import com.essenza.draco.modules.inventory.domain.dto.purchase.PurchaseOrderDtos.StatusRequest;

public interface CancelPurchaseOrderUseCase {
    OrderDetailDto cancel(long id, StatusRequest request);
}
