package com.essenza.draco.modules.marketplace.application.service.payout;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.BatchDetailDto;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.ItemDto;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.PayRequest;
import com.essenza.draco.modules.marketplace.application.input.payout.PayAllPayoutItemsUseCase;
import com.essenza.draco.modules.marketplace.application.port.PayoutStore.BatchRow;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.payout.PayoutRules.ItemStatus;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Todos los pagos pendientes del lote (todo o nada). */
@Service
@Transactional
public class PayAllPayoutItemsService implements PayAllPayoutItemsUseCase {

    private final PayoutSupport support;
    private final ActorProvider actors;

    public PayAllPayoutItemsService(PayoutSupport support, ActorProvider actors) {
        this.support = support;
        this.actors = actors;
    }

    @Override
    public BatchDetailDto payAll(long batchId, PayRequest request) {
        RequestActor actor = actors.current().require(MarketplacePermissions.BILLING_MANAGE);
        BatchRow batch = support.openBatch(actor, batchId);
        List<ItemDto> pending = support.store.items(batchId).stream().filter(i -> ItemStatus.PENDING.name().equals(i.status()))
                .sorted(java.util.Comparator.comparingLong(ItemDto::id)).toList();
        MarketplaceRuleViolation.check(!pending.isEmpty(), "El lote no tiene pagos pendientes.");
        for (ItemDto item : pending) {
            support.settle(actor, batch, support.store.lockItem(batchId, item.id()).orElseThrow(), request);
        }
        support.refresh(batchId, null);
        return support.detail(actor, batchId);
    }
}
