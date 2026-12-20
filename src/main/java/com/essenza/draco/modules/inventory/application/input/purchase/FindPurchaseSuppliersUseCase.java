package com.essenza.draco.modules.inventory.application.input.purchase;

import com.essenza.draco.modules.inventory.domain.dto.purchase.PurchaseOrderDtos.SupplierOptionDto;
import java.util.List;

public interface FindPurchaseSuppliersUseCase {
    List<SupplierOptionDto> supplierOptions();
}
