package com.essenza.draco.modules.marketplace.application.services.payout;

import java.time.Clock;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.PayoutDtos.BankDto;
import com.essenza.draco.modules.marketplace.domain.dto.PayoutDtos.SaveBankRequest;
import com.essenza.draco.modules.marketplace.application.input.payout.UpdateBankUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.PayoutStore;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.payout.PayoutRules;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Edita una entidad del catálogo. */
@Service
@Transactional
public class UpdateBankService implements UpdateBankUseCase {

    private final PayoutSupport support;
    private final ActorProvider actors;
    private final Clock clock;

    public UpdateBankService(PayoutSupport support, ActorProvider actors, Clock marketplaceClock) {
        this.support = support;
        this.actors = actors;
        this.clock = marketplaceClock;
    }

    @Override
    public BankDto updateBank(long id, SaveBankRequest request) {
        RequestActor actor = actors.current().require(MarketplacePermissions.BILLING_MANAGE);
        MarketplaceRuleViolation.check(request != null, "Faltan los datos de la entidad.");
        PayoutStore.BankRow current = support.store.banks(true).stream().filter(b -> b.id() == id).findFirst()
                .orElseThrow(() -> new NotFoundException("No se encontró la entidad " + id + "."));
        String name = PayoutFormatSupport.blank(request.name()) == null ? current.name() : request.name().trim();
        String kind = request.kind() == null ? current.kind() : PayoutFormatSupport.upper(request.kind());
        String ach = request.achCode() == null ? current.achCode() : PayoutFormatSupport.blank(request.achCode());
        PayoutRules.checkBank(name, kind, ach);
        support.store.updateBank(id, name, kind, ach, request.active() == null ? current.active() : request.active(),
                request.position() == null ? current.position() : request.position(), actor.userId(), clock.instant());
        if (request.wompiBankId() != null) {
            support.store.setProviderBankId(id, PayoutFormatSupport.providerBankId(request.wompiBankId()));
        }
        return support.store.banks(true).stream().filter(b -> b.id() == id).findFirst().map(PayoutFormatSupport::bankDto).orElseThrow();
    }
}
