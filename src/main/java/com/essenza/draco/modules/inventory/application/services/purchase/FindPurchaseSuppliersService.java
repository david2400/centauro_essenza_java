package com.essenza.draco.modules.inventory.application.services.purchase;

import java.util.List;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.SupplierOptionDto;
import com.essenza.draco.modules.inventory.application.input.purchase.FindPurchaseSuppliersUseCase;
import com.essenza.draco.modules.inventory.application.output.repository.PurchaseOrderStore;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class FindPurchaseSuppliersService implements FindPurchaseSuppliersUseCase {
    private final PurchaseOrderStore store;
    private final PurchaseOrderSupport support;

    @Override
    public List<SupplierOptionDto> supplierOptions() {
        support.view();
        return store.supplierOptions();
    }
}
