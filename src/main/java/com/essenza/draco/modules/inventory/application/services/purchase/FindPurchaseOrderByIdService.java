package com.essenza.draco.modules.inventory.application.services.purchase;

import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.OrderDetailDto;
import com.essenza.draco.modules.inventory.application.input.purchase.FindPurchaseOrderByIdUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class FindPurchaseOrderByIdService implements FindPurchaseOrderByIdUseCase {
    private final PurchaseOrderSupport support;

    @Override
    public OrderDetailDto get(long id) {
        return support.detail(support.view(), id);
    }
}
