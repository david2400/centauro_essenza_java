package com.essenza.draco.modules.marketplace.application.service.payout;

import java.time.Clock;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.BatchDetailDto;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.ItemDto;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.ReasonRequest;
import com.essenza.draco.modules.marketplace.application.input.payout.RejectPayoutItemUseCase;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.payout.PayoutRules.ItemStatus;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** El banco rechazó la transferencia (o se decide no pagar): no se asienta nada y el vendedor vuelve a quedar libre. */
@Service
@Transactional
public class RejectPayoutItemService implements RejectPayoutItemUseCase {

    private final PayoutSupport support;
    private final ActorProvider actors;
    private final Clock clock;

    public RejectPayoutItemService(PayoutSupport support, ActorProvider actors, Clock marketplaceClock) {
        this.support = support;
        this.actors = actors;
        this.clock = marketplaceClock;
    }

    @Override
    public BatchDetailDto reject(long batchId, long itemId, ReasonRequest request) {
        RequestActor actor = actors.current().require(MarketplacePermissions.BILLING_MANAGE);
        support.openBatch(actor, batchId);
        String reason = PayoutSupport.reason(request);
        ItemDto item = support.store.lockItem(batchId, itemId).orElseThrow(() -> new NotFoundException("Pago no encontrado: " + itemId));
        MarketplaceRuleViolation.check(ItemStatus.PENDING.name().equals(item.status()), "Ese pago ya no está pendiente.");
        support.store.settleItem(itemId, ItemStatus.REJECTED.name(), null, null, reason, actor.userId(), actor.displayName(), clock.instant());
        support.refresh(batchId, null);
        return support.detail(actor, batchId);
    }
}
