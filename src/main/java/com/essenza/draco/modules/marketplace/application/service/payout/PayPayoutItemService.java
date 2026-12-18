package com.essenza.draco.modules.marketplace.application.service.payout;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.BatchDetailDto;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.ItemDto;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.PayRequest;
import com.essenza.draco.modules.marketplace.application.input.payout.PayPayoutItemUseCase;
import com.essenza.draco.modules.marketplace.application.port.PayoutStore.BatchRow;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Marca un pago como hecho: asienta la liquidación (no más de lo que la tienda le debe hoy). */
@Service
@Transactional
public class PayPayoutItemService implements PayPayoutItemUseCase {

    private final PayoutSupport support;
    private final ActorProvider actors;

    public PayPayoutItemService(PayoutSupport support, ActorProvider actors) {
        this.support = support;
        this.actors = actors;
    }

    @Override
    public BatchDetailDto pay(long batchId, long itemId, PayRequest request) {
        RequestActor actor = actors.current().require(MarketplacePermissions.BILLING_MANAGE);
        BatchRow batch = support.openBatch(actor, batchId);
        ItemDto item = support.store.lockItem(batchId, itemId).orElseThrow(() -> new NotFoundException("Pago no encontrado: " + itemId));
        support.settle(actor, batch, item, request);
        support.refresh(batchId, null);
        return support.detail(actor, batchId);
    }
}
