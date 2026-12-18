package com.essenza.draco.modules.inventory.application.services.purchase;

import static com.essenza.draco.modules.inventory.application.services.purchase.PurchaseOrderSupport.*;

import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.OrderDetailDto;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.StatusRequest;
import com.essenza.draco.modules.inventory.application.input.purchase.SendPurchaseOrderUseCase;
import com.essenza.draco.modules.inventory.application.output.repository.PurchaseOrderStore;
import com.essenza.draco.modules.inventory.domain.model.purchase.PurchaseOrderRules;
import com.essenza.draco.modules.inventory.domain.model.purchase.PurchaseOrderRules.Status;
import com.essenza.draco.shared.exceptions.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class SendPurchaseOrderService implements SendPurchaseOrderUseCase {
    private final PurchaseOrderStore store;
    private final PurchaseOrderSupport support;

    @Override
    public OrderDetailDto send(long id, StatusRequest request) {
        var actor = support.require(MANAGE);
        var row = support.load(actor, id, true);
        var supplier = store.supplier(row.summary().supplierId())
                .orElseThrow(() -> new NotFoundException("No se encontró el proveedor de la orden."));
        PurchaseOrderRules.checkSend(status(row), "ACTIVE".equals(supplier.status()), row.summary().total(), supplier.minOrderAmount());
        return support.transition(actor, row, request, Status.SENT, "SEND", null, true, false);
    }
}
