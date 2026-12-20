package com.essenza.draco.modules.marketplace.application.services.payout;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.PayoutDtos.BatchDetailDto;
import com.essenza.draco.modules.marketplace.domain.dto.PayoutDtos.CreateBatchRequest;
import com.essenza.draco.modules.marketplace.domain.dto.PayoutDtos.CreateItem;
import com.essenza.draco.modules.marketplace.domain.dto.PayoutDtos.PayeeDto;
import com.essenza.draco.modules.marketplace.application.input.payout.CreatePayoutBatchUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.PayoutStore.SellerRef;
import com.essenza.draco.modules.marketplace.application.output.repository.PayoutStore.Stored;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.payout.PayoutRules;
import com.essenza.draco.modules.marketplace.domain.payout.PayoutRules.BankAccount;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Arma un lote con los vendedores elegidos; copia la cuenta bancaria de cada uno. */
@Service
@Transactional
public class CreatePayoutBatchService implements CreatePayoutBatchUseCase {

    static final int MAX_ITEMS = 500;

    private final PayoutSupport support;
    private final ActorProvider actors;
    private final Clock clock;

    public CreatePayoutBatchService(PayoutSupport support, ActorProvider actors, Clock marketplaceClock) {
        this.support = support;
        this.actors = actors;
        this.clock = marketplaceClock;
    }

    @Override
    public BatchDetailDto create(CreateBatchRequest request) {
        RequestActor actor = actors.current().require(MarketplacePermissions.BILLING_MANAGE);
        MarketplaceRuleViolation.check(request != null && request.items() != null && !request.items().isEmpty(),
                "Elige al menos un vendedor para el lote.");
        MarketplaceRuleViolation.check(request.items().size() <= MAX_ITEMS, "Un lote admite máximo " + MAX_ITEMS + " vendedores.");
        Map<Long, PayeeDto> payable = new java.util.HashMap<>();
        support.payees(actor.companyId(), true).forEach(p -> payable.put(p.sellerId(), p));
        Map<Long, SellerRef> sellers = support.store.sellers(actor.companyId());
        Map<Long, Stored> accounts = support.store.bankAccounts(actor.companyId());
        Set<Long> seen = new HashSet<>();
        record Line(SellerRef seller, BigDecimal amount, BankAccount account) {
        }
        List<Line> lines = new ArrayList<>();
        for (CreateItem item : request.items()) {
            MarketplaceRuleViolation.check(item != null && item.sellerId() != null, "Cada pago debe indicar el vendedor.");
            MarketplaceRuleViolation.check(seen.add(item.sellerId()), "El vendedor " + item.sellerId() + " está repetido.");
            SellerRef seller = sellers.get(item.sellerId());
            if (seller == null) {
                throw new NotFoundException("No se encontró el vendedor " + item.sellerId() + ".");
            }
            PayeeDto payee = payable.get(seller.id());
            if (payee != null && payee.pendingBatchId() != null) {
                throw new ConflictException(seller.name() + " ya tiene un pago pendiente en el lote " + payee.pendingBatchNumber() + ".");
            }
            BigDecimal amount = PayoutRules.itemAmount(item.amount(), payee == null ? BigDecimal.ZERO : payee.payable(), seller.name());
            Stored account = accounts.get(seller.id());
            MarketplaceRuleViolation.check(account != null, seller.name() + " no tiene cuenta bancaria registrada.");
            lines.add(new Line(seller, amount, account.account()));
        }
        Instant now = clock.instant();
        long id = support.store.insertBatch(actor.companyId(), support.holdDays, PayoutSupport.clip(request.note(), 500), actor.userId(), actor.displayName(), now);
        support.store.setBatchNumber(id, PayoutRules.number(id));
        for (Line line : lines) {
            try {
                support.store.insertItem(id, line.seller(), line.amount(), "COP", line.account(), now);
            } catch (org.springframework.dao.DataIntegrityViolationException ex) {
                throw new ConflictException(line.seller().name() + " ya tiene un pago pendiente en otro lote.");
            }
        }
        return support.detail(actor, id);
    }
}
