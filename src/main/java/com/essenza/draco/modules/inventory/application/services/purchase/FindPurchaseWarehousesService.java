package com.essenza.draco.modules.inventory.application.services.purchase;

import java.util.List;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.OptionDto;
import com.essenza.draco.modules.inventory.application.input.purchase.FindPurchaseWarehousesUseCase;
import com.essenza.draco.modules.inventory.application.output.repository.PurchaseOrderStore;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class FindPurchaseWarehousesService implements FindPurchaseWarehousesUseCase {
    private final PurchaseOrderStore store;
    private final PurchaseOrderSupport support;

    @Override
    public List<OptionDto> warehouseOptions() {
        support.view();
        return store.warehouseOptions();
    }
}
