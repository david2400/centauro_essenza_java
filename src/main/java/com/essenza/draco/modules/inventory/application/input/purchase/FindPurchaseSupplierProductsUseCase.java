package com.essenza.draco.modules.inventory.application.input.purchase;

import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.SupplierProductDto;
import java.util.List;

public interface FindPurchaseSupplierProductsUseCase {
    List<SupplierProductDto> supplierProducts(long supplierId);
}
