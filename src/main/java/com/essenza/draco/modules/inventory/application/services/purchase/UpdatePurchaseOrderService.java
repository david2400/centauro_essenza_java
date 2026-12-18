package com.essenza.draco.modules.inventory.application.services.purchase;

import static com.essenza.draco.modules.inventory.application.services.purchase.PurchaseOrderSupport.*;

import java.time.Instant;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.OrderDetailDto;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.SaveOrderRequest;
import com.essenza.draco.modules.inventory.application.input.purchase.UpdatePurchaseOrderUseCase;
import com.essenza.draco.modules.inventory.application.output.repository.PurchaseOrderStore;
import com.essenza.draco.modules.inventory.domain.model.purchase.PurchaseOrderRules;
import com.essenza.draco.modules.inventory.domain.model.purchase.PurchaseOrderRules.Status;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class UpdatePurchaseOrderService implements UpdatePurchaseOrderUseCase {
    private final PurchaseOrderStore store;
    private final PurchaseOrderSupport support;

    @Override
    public OrderDetailDto update(long id, SaveOrderRequest request) {
        var actor = support.require(MANAGE);
        var row = support.load(actor, id, true);
        PurchaseOrderRules.checkEditable(status(row));
        var draft = support.draft(request);
        Instant now = support.clock().instant();
        if (!store.updateOrder(id, lock(row, request.lockVersion()), draft.supplier().id(), request.warehouseId(), request.expectedDate(),
                clip(request.notes(), 1000), PurchaseOrderRules.total(draft.lines()), now)) {
            throw stale();
        }
        store.replaceLines(id, draft.newLines());
        store.addEvent(id, "EDIT", Status.DRAFT.name(), Status.DRAFT.name(), null, actor.userId(), actor.displayName(), now);
        return support.detail(actor, id);
    }
}
