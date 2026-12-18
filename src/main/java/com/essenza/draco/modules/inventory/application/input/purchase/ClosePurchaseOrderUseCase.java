package com.essenza.draco.modules.inventory.application.input.purchase;

import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.OrderDetailDto;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.StatusRequest;

public interface ClosePurchaseOrderUseCase {
    OrderDetailDto close(long id, StatusRequest request);
}
