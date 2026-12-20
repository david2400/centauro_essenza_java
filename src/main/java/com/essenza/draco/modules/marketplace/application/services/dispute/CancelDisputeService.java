package com.essenza.draco.modules.marketplace.application.services.dispute;

import java.time.Clock;
import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.DisputeDtos.CancelRequest;
import com.essenza.draco.modules.marketplace.domain.dto.DisputeDtos.DisputeDetailDto;
import com.essenza.draco.modules.marketplace.application.input.dispute.CancelDisputeUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.DisputeStore.DisputeRow;
import com.essenza.draco.modules.marketplace.domain.dispute.DisputeWorkflow;
import com.essenza.draco.modules.marketplace.domain.dispute.DisputeWorkflow.Status;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Cancela el reclamo con motivo. */
@Service
@Transactional
public class CancelDisputeService implements CancelDisputeUseCase {

    private final DisputeSupport support;
    private final ActorProvider actors;
    private final Clock clock;

    public CancelDisputeService(DisputeSupport support, ActorProvider actors, Clock marketplaceClock) {
        this.support = support;
        this.actors = actors;
        this.clock = marketplaceClock;
    }

    @Override
    public DisputeDetailDto cancel(long id, CancelRequest request) {
        RequestActor actor = actors.current().require(MarketplacePermissions.DISPUTES_MANAGE);
        DisputeRow row = support.load(actor, id, true);
        Status status = Status.valueOf(row.summary().status());
        DisputeWorkflow.checkCancel(status, request == null ? null : request.reason());
        Instant now = clock.instant();
        if (!support.store.cancel(id, DisputeSupport.lock(row, request.lockVersion()), DisputeSupport.clip(request.reason(), 1000), actor.userId(), now)) {
            throw DisputeSupport.stale();
        }
        support.store.addEvent(id, "CANCEL", status.name(), Status.CANCELLED.name(), DisputeSupport.clip(request.reason(), 1000), actor.userId(),
                actor.displayName(), now);
        return support.detail(actor, id);
    }
}
