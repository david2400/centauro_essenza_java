package com.essenza.draco.modules.marketplace.application.service.payout;

import java.time.Clock;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.BankAccountDto;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.SaveBankAccountRequest;
import com.essenza.draco.modules.marketplace.application.input.payout.SaveSellerBankAccountUseCase;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.payout.PayoutRules;
import com.essenza.draco.modules.marketplace.domain.payout.PayoutRules.BankAccount;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Registra o reemplaza la cuenta bancaria de un vendedor. */
@Service
@Transactional
public class SaveSellerBankAccountService implements SaveSellerBankAccountUseCase {

    private final PayoutSupport support;
    private final ActorProvider actors;
    private final Clock clock;

    public SaveSellerBankAccountService(PayoutSupport support, ActorProvider actors, Clock marketplaceClock) {
        this.support = support;
        this.actors = actors;
        this.clock = marketplaceClock;
    }

    @Override
    public BankAccountDto saveBankAccount(long sellerId, SaveBankAccountRequest request) {
        RequestActor actor = actors.current().require(MarketplacePermissions.BILLING_MANAGE);
        support.requireSeller(actor, sellerId);
        MarketplaceRuleViolation.check(request != null, "Faltan los datos de la cuenta.");
        PayoutRules.BankRef bank = request.bankId() == null ? null
                : support.store.bank(request.bankId()).orElseThrow(() -> new NotFoundException("No se encontró la entidad " + request.bankId() + "."));
        BankAccount account = PayoutRules.checkBankAccount(bank, request.accountType(), request.accountNumber(), request.keyType(),
                request.holderName(), request.holderDocType(), request.holderDocNumber());
        support.store.saveBankAccount(actor.companyId(), sellerId, account, actor.userId(), actor.displayName(), clock.instant());
        return support.store.bankAccount(actor.companyId(), sellerId).map(stored -> PayoutSupport.dto(stored, true)).orElseThrow();
    }
}
