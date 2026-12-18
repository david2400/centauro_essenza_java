package com.essenza.draco.modules.inventory.application.input.purchase;

import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.OrderSummaryDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SearchPurchaseOrdersUseCase {
    Page<OrderSummaryDto> search(String status, Long supplierId, String q, Pageable pageable);
}
