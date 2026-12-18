package com.essenza.draco.modules.inventory.application.input.purchase;

import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.OrderDetailDto;

public interface FindPurchaseOrderByIdUseCase {
    OrderDetailDto get(long id);
}
