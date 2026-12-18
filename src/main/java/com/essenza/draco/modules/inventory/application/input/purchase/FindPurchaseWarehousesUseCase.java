package com.essenza.draco.modules.inventory.application.input.purchase;

import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.OptionDto;
import java.util.List;

public interface FindPurchaseWarehousesUseCase {
    List<OptionDto> warehouseOptions();
}
