package com.essenza.draco.modules.inventory.application.services.purchase;

import static com.essenza.draco.modules.inventory.application.services.purchase.PurchaseOrderSupport.*;

import java.time.Instant;
import java.time.LocalDate;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.OrderDetailDto;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.SaveOrderRequest;
import com.essenza.draco.modules.inventory.application.input.purchase.CreatePurchaseOrderUseCase;
import com.essenza.draco.modules.inventory.application.output.repository.PurchaseOrderStore;
import com.essenza.draco.modules.inventory.domain.model.purchase.PurchaseOrderRules;
import com.essenza.draco.modules.inventory.domain.model.purchase.PurchaseOrderRules.Status;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class CreatePurchaseOrderService implements CreatePurchaseOrderUseCase {
    private final PurchaseOrderStore store;
    private final PurchaseOrderSupport support;

    @Override
    public OrderDetailDto create(SaveOrderRequest request) {
        var actor = support.require(MANAGE);
        var draft = support.draft(request);
        Instant now = support.clock().instant();
        LocalDate expected = request.expectedDate() != null ? request.expectedDate()
                : draft.supplier().leadTimeDays() == null ? null : LocalDate.now(support.clock()).plusDays(draft.supplier().leadTimeDays());
        long id = store.insertOrder(actor.companyId(), draft.supplier(), request.warehouseId(), expected, clip(request.notes(), 1000),
                PurchaseOrderRules.total(draft.lines()), actor.userId(), actor.displayName(), now);
        store.setOrderNumber(id, PurchaseOrderRules.orderNumber(id));
        store.replaceLines(id, draft.newLines());
        store.addEvent(id, "CREATE", null, Status.DRAFT.name(), null, actor.userId(), actor.displayName(), now);
        return support.detail(actor, id);
    }
}
