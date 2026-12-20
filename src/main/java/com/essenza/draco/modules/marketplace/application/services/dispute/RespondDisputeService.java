package com.essenza.draco.modules.marketplace.application.services.dispute;

import java.time.Clock;
import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.DisputeDtos.DisputeDetailDto;
import com.essenza.draco.modules.marketplace.domain.dto.DisputeDtos.RespondRequest;
import com.essenza.draco.modules.marketplace.application.input.dispute.RespondDisputeUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.DisputeStore.DisputeRow;
import com.essenza.draco.modules.marketplace.domain.dispute.DisputeWorkflow;
import com.essenza.draco.modules.marketplace.domain.dispute.DisputeWorkflow.Status;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Registra la respuesta del vendedor al reclamo. */
@Service
@Transactional
public class RespondDisputeService implements RespondDisputeUseCase {

    private final DisputeSupport support;
    private final ActorProvider actors;
    private final Clock clock;

    public RespondDisputeService(DisputeSupport support, ActorProvider actors, Clock marketplaceClock) {
        this.support = support;
        this.actors = actors;
        this.clock = marketplaceClock;
    }

    @Override
    public DisputeDetailDto respond(long id, RespondRequest request) {
        RequestActor actor = actors.current().require(MarketplacePermissions.DISPUTES_MANAGE);
        DisputeRow row = support.load(actor, id, true);
        Status status = Status.valueOf(row.summary().status());
        DisputeWorkflow.checkRespond(status, request == null ? null : request.response());
        Instant now = clock.instant();
        if (!support.store.respond(id, DisputeSupport.lock(row, request.lockVersion()), DisputeSupport.clip(request.response(), 1000), now)) {
            throw DisputeSupport.stale();
        }
        support.store.addEvent(id, "RESPOND", status.name(), Status.SELLER_RESPONDED.name(), DisputeSupport.clip(request.response(), 1000),
                actor.userId(), actor.displayName(), now);
        return support.detail(actor, id);
    }
}
