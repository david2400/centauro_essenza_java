package com.essenza.draco.modules.inventory.application.services.purchase;

import static com.essenza.draco.modules.inventory.application.services.purchase.PurchaseOrderSupport.*;

import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.OrderDetailDto;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.StatusRequest;
import com.essenza.draco.modules.inventory.application.input.purchase.ClosePurchaseOrderUseCase;
import com.essenza.draco.modules.inventory.domain.model.purchase.PurchaseOrderRules;
import com.essenza.draco.modules.inventory.domain.model.purchase.PurchaseOrderRules.Status;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class ClosePurchaseOrderService implements ClosePurchaseOrderUseCase {
    private final PurchaseOrderSupport support;

    @Override
    public OrderDetailDto close(long id, StatusRequest request) {
        var actor = support.require(MANAGE);
        var row = support.load(actor, id, true);
        String reason = request == null ? null : request.reason();
        PurchaseOrderRules.checkClose(status(row), reason);
        return support.transition(actor, row, request, Status.CLOSED, "CLOSE", clip(reason, 500), false, true);
    }
}
