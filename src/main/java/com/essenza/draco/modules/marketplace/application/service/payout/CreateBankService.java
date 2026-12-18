package com.essenza.draco.modules.marketplace.application.service.payout;

import java.time.Clock;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.BankDto;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.SaveBankRequest;
import com.essenza.draco.modules.marketplace.application.input.payout.CreateBankUseCase;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.payout.PayoutRules;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Agrega una entidad al catálogo (cualquier banco, banco digital, billetera o cooperativa que falte). */
@Service
@Transactional
public class CreateBankService implements CreateBankUseCase {

    private final PayoutSupport support;
    private final ActorProvider actors;
    private final Clock clock;

    public CreateBankService(PayoutSupport support, ActorProvider actors, Clock marketplaceClock) {
        this.support = support;
        this.actors = actors;
        this.clock = marketplaceClock;
    }

    @Override
    public BankDto createBank(SaveBankRequest request) {
        RequestActor actor = actors.current().require(MarketplacePermissions.BILLING_MANAGE);
        MarketplaceRuleViolation.check(request != null, "Faltan los datos de la entidad.");
        String kind = PayoutFormatSupport.upper(request.kind());
        String ach = PayoutFormatSupport.blank(request.achCode());
        PayoutRules.checkBank(request.name(), kind, ach);
        String name = request.name().trim();
        String code = PayoutFormatSupport.blank(request.code()) != null ? request.code().trim().toUpperCase(Locale.ROOT)
                : PayoutFormatSupport.codeOf(name);
        MarketplaceRuleViolation.check(code.matches("[A-Z0-9_]{2,40}"), "El código interno solo lleva letras, números y _ (2 a 40).");
        if (support.store.bankCodeExists(code)) {
            throw new ConflictException("Ya existe una entidad con el código " + code + ".");
        }
        long id = support.store.insertBank(code, name, kind, ach, request.position() == null ? 100 : request.position(), actor.userId(),
                clock.instant());
        if (request.wompiBankId() != null) {
            support.store.setProviderBankId(id, PayoutFormatSupport.providerBankId(request.wompiBankId()));
        }
        return support.store.banks(true).stream().filter(b -> b.id() == id).findFirst().map(PayoutFormatSupport::bankDto).orElseThrow();
    }
}
