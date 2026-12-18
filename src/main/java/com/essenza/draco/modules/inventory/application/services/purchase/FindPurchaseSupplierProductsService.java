package com.essenza.draco.modules.inventory.application.services.purchase;

import java.util.List;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.SupplierProductDto;
import com.essenza.draco.modules.inventory.application.input.purchase.FindPurchaseSupplierProductsUseCase;
import com.essenza.draco.modules.inventory.application.output.repository.PurchaseOrderStore;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class FindPurchaseSupplierProductsService implements FindPurchaseSupplierProductsUseCase {
    private final PurchaseOrderStore store;
    private final PurchaseOrderSupport support;

    @Override
    public List<SupplierProductDto> supplierProducts(long supplierId) {
        support.view();
        return List.copyOf(store.supplierProducts(supplierId).values());
    }
}
