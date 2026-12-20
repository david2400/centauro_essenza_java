package com.essenza.draco.modules.inventory.application.input.purchase;

import com.essenza.draco.modules.inventory.domain.dto.purchase.PurchaseOrderDtos.OrderDetailDto;
import com.essenza.draco.modules.inventory.domain.dto.purchase.PurchaseOrderDtos.SaveOrderRequest;

public interface UpdatePurchaseOrderUseCase {
    OrderDetailDto update(long id, SaveOrderRequest request);
}
