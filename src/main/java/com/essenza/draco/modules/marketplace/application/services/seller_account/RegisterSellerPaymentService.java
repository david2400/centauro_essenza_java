package com.essenza.draco.modules.marketplace.application.services.seller_account;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.BillingDtos.SellerAccountDto;
import com.essenza.draco.modules.marketplace.domain.dto.BillingDtos.SellerPaymentRequest;
import com.essenza.draco.modules.marketplace.application.input.seller_account.GetSellerStatementUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller_account.RegisterSellerPaymentUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerLedgerStore;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerLedgerStore.NewEntry;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.plan.Money;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Pago recibido del vendedor (transferencia, consignación…). Lo registra una persona. */
@Service
public class RegisterSellerPaymentService implements RegisterSellerPaymentUseCase {

    private final SellerLedgerStore ledger;
    private final ActorProvider actors;
    private final SellerAccountSupport support;
    private final GetSellerStatementUseCase statement;

    public RegisterSellerPaymentService(SellerLedgerStore ledger, ActorProvider actors, SellerAccountSupport support,
                                        GetSellerStatementUseCase statement) {
        this.ledger = ledger;
        this.actors = actors;
        this.support = support;
        this.statement = statement;
    }

    @Override
    @Transactional
    public SellerAccountDto registerPayment(long sellerId, SellerPaymentRequest request) {
        RequestActor actor = actors.current().require(MarketplacePermissions.BILLING_MANAGE);
        support.seller(actor, sellerId, true);
        String currency = support.currencyOf(actor, sellerId);
        BigDecimal amount = Money.amount(request.amount(), currency, "El valor del pago");
        MarketplaceRuleViolation.check(amount.signum() > 0, "El valor del pago debe ser mayor que cero.");
        MarketplaceRuleViolation.check(amount.compareTo(SellerAccountSupport.MAX_AMOUNT) < 0, "El valor del pago es demasiado alto.");
        LocalDate date = support.dateOf(request.date());
        String reference = SellerAccountSupport.clip(request.reference(), 80);
        MarketplaceRuleViolation.check(reference != null, "Indica la referencia del pago (comprobante o transacción).");
        boolean posted = ledger.post(actor.companyId(), new NewEntry(sellerId, "PAYMENT", amount.negate(), currency, date, null,
                BigDecimal.ZERO, reference, null, null, "PAY:" + SellerAccountSupport.key(request.key()),
                SellerAccountSupport.clip(request.note(), 500)),
                actor.userId(), actor.displayName(), support.clock().instant());
        if (!posted) {
            throw new ConflictException("Ese pago ya estaba registrado.");
        }
        return statement.statement(sellerId, null);
    }
}
