package com.essenza.draco.modules.marketplace.application.services.dispute;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;

import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.DisputeDtos.DisputeDetailDto;
import com.essenza.draco.modules.marketplace.domain.dto.DisputeDtos.ResolveRequest;
import com.essenza.draco.modules.marketplace.application.input.dispute.ResolveDisputeUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.DisputeStore.DisputeRow;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerLedgerStore;
import com.essenza.draco.modules.marketplace.application.input.seller_proceeds.RefundSellerProceedsUseCase;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.dispute.DisputeWorkflow;
import com.essenza.draco.modules.marketplace.domain.dispute.DisputeWorkflow.Resolution;
import com.essenza.draco.modules.marketplace.domain.dispute.DisputeWorkflow.Status;
import com.essenza.draco.modules.marketplace.domain.plan.Money;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Decide el reclamo: reembolso o cambio, el cargo al vendedor en su estado de cuenta y la reversa de abonos. */
@Service
@Transactional
public class ResolveDisputeService implements ResolveDisputeUseCase {

    private final DisputeSupport support;
    private final ActorProvider actors;
    private final SellerLedgerStore ledger;
    private final Clock clock;
    @Nullable
    private final RefundSellerProceedsUseCase proceeds;

    public ResolveDisputeService(DisputeSupport support, ActorProvider actors, SellerLedgerStore ledger, Clock marketplaceClock,
                                 @Nullable RefundSellerProceedsUseCase proceeds) {
        this.support = support;
        this.actors = actors;
        this.ledger = ledger;
        this.clock = marketplaceClock;
        this.proceeds = proceeds;
    }

    @Override
    public DisputeDetailDto resolve(long id, ResolveRequest request) {
        RequestActor actor = actors.current().require(MarketplacePermissions.DISPUTES_RESOLVE);
        MarketplaceRuleViolation.check(request != null, "Faltan los datos de la decisión.");
        DisputeRow row = support.load(actor, id, true);
        Status status = Status.valueOf(row.summary().status());
        Resolution resolution = DisputeWorkflow.parse(Resolution.class, request.resolution(), "La decisión");
        BigDecimal amount = request.amount() == null ? null : Money.amount(request.amount(), "COP", "El reembolso");
        BigDecimal charge = request.sellerCharge() == null ? null : Money.amount(request.sellerCharge(), "COP", "El cargo al vendedor");
        Status next = DisputeWorkflow.checkResolve(status, row.summary().respondBy(), LocalDate.now(clock), resolution, amount,
                charge, row.orderTotal(), request.note());
        if (request.devolutionId() != null) {
            MarketplaceRuleViolation.check(support.store.devolutionOfOrder(request.devolutionId(), row.summary().orderId()),
                    "La devolución " + request.devolutionId() + " no es de esta orden.");
        }
        Instant now = clock.instant();
        String note = DisputeSupport.clip(request.note(), 1000);
        if (!support.store.resolve(id, DisputeSupport.lock(row, request.lockVersion()), next.name(), resolution.name(), amount, charge, note,
                request.devolutionId(), actor.userId(), now)) {
            throw DisputeSupport.stale();
        }
        if (charge != null && charge.signum() > 0) {
            // Cargo al vendedor: suma a lo que le debe a la plataforma (vence en la fecha de la decisión).
            LocalDate today = LocalDate.now(clock);
            ledger.post(actor.companyId(), new SellerLedgerStore.NewEntry(row.summary().sellerId(), "DISPUTE_CHARGE", charge, "COP",
                    today, today, BigDecimal.ZERO, row.summary().number(), null, null, "DSP:" + id, note), actor.userId(),
                    actor.displayName(), now);
        }
        if (proceeds != null && resolution == Resolution.REFUND && amount != null && amount.signum() > 0) {
            // Si la tienda cobró la orden, el reembolso al comprador sale de lo que se le abonó al vendedor.
            proceeds.refund(actor.companyId(), row.summary().sellerId(), row.summary().orderId(), row.summary().number(),
                    "DSP-REFUND:" + id, amount, note, actor.userId(), actor.displayName());
        }
        support.store.addEvent(id, "RESOLVE", status.name(), next.name(), resolution.name() + " · " + note, actor.userId(),
                actor.displayName(), now);
        return support.detail(actor, id);
    }
}
