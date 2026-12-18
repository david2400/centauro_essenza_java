package com.essenza.draco.modules.marketplace.application.service.payout;

import java.time.Clock;
import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.BatchDetailDto;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.ItemDto;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.ReasonRequest;
import com.essenza.draco.modules.marketplace.application.input.payout.CancelPayoutBatchUseCase;
import com.essenza.draco.modules.marketplace.application.port.PayoutStore.BatchRow;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.payout.PayoutRules.BatchStatus;
import com.essenza.draco.modules.marketplace.domain.payout.PayoutRules.ItemStatus;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Anula el lote si aún no se pagó nada. */
@Service
@Transactional
public class CancelPayoutBatchService implements CancelPayoutBatchUseCase {

    private final PayoutSupport support;
    private final ActorProvider actors;
    private final Clock clock;

    public CancelPayoutBatchService(PayoutSupport support, ActorProvider actors, Clock marketplaceClock) {
        this.support = support;
        this.actors = actors;
        this.clock = marketplaceClock;
    }

    @Override
    public BatchDetailDto cancel(long batchId, ReasonRequest request) {
        RequestActor actor = actors.current().require(MarketplacePermissions.BILLING_MANAGE);
        BatchRow batch = support.openBatch(actor, batchId);
        String reason = PayoutSupport.reason(request);
        MarketplaceRuleViolation.check(batch.summary().paid() == 0, "El lote ya tiene pagos hechos: rechaza los pendientes uno a uno.");
        Instant now = clock.instant();
        for (ItemDto item : support.store.items(batchId)) {
            if (ItemStatus.PENDING.name().equals(item.status())) {
                support.store.settleItem(item.id(), ItemStatus.REJECTED.name(), null, null, reason, actor.userId(), actor.displayName(), now);
            }
        }
        support.store.setBatchStatus(batchId, BatchStatus.CANCELLED.name(), reason, now);
        return support.detail(actor, batchId);
    }
}
