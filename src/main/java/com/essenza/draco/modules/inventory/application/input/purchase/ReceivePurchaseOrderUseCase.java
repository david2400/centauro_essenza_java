package com.essenza.draco.modules.inventory.application.input.purchase;

import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.OrderDetailDto;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.ReceiveRequest;

public interface ReceivePurchaseOrderUseCase {
    OrderDetailDto receive(long id, ReceiveRequest request);
}
