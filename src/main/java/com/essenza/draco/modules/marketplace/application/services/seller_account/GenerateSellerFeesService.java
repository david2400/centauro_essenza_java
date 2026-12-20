package com.essenza.draco.modules.marketplace.application.services.seller_account;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.BillingDtos.FeeRunDto;
import com.essenza.draco.modules.marketplace.application.input.seller_account.GenerateSellerFeesUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.AssignmentStore;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerLedgerStore;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerLedgerStore.NewEntry;
import com.essenza.draco.modules.marketplace.application.services.AgreedTerms;
import com.essenza.draco.modules.marketplace.application.services.AgreedTerms.InForce;
import com.essenza.draco.modules.marketplace.application.input.consignment.CalculateConsignmentUnitDaysUseCase;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.billing.FeeCycle;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/**
 * Mensualidades del ciclo para los vendedores externos de la empresa. Cobra la vigencia en curso
 * el día de cobro (día 1 por adelantado, último día vencido). Repetir no duplica: un cobro por
 * vendedor y ciclo. Incluye el almacenamiento de la consignación en ciclos cerrados.
 */
@Service
public class GenerateSellerFeesService implements GenerateSellerFeesUseCase {

    private final SellerLedgerStore ledger;
    private final AssignmentStore assignments;
    private final ActorProvider actors;
    private final Clock clock;
    private final CalculateConsignmentUnitDaysUseCase consignment;

    public GenerateSellerFeesService(SellerLedgerStore ledger, AssignmentStore assignments, ActorProvider actors,
                                     Clock marketplaceClock, @Nullable CalculateConsignmentUnitDaysUseCase consignment) {
        this.ledger = ledger;
        this.assignments = assignments;
        this.actors = actors;
        this.clock = marketplaceClock;
        this.consignment = consignment;
    }

    @Override
    @Transactional
    public FeeRunDto generateFees(String cycleText) {
        RequestActor actor = actors.current().require(MarketplacePermissions.BILLING_MANAGE);
        YearMonth cycle = FeeCycle.parse(cycleText);
        LocalDate today = LocalDate.now(clock);
        MarketplaceRuleViolation.check(!cycle.atDay(1).isAfter(today), "No se generan mensualidades de ciclos futuros.");
        int created = 0;
        int existing = 0;
        int withoutFee = 0;
        BigDecimal total = BigDecimal.ZERO;
        List<String> notYet = new ArrayList<>();
        Instant now = clock.instant();
        for (Long sellerId : ledger.billableSellers(actor.companyId())) {
            Optional<InForce> charging = chargingAssignment(actor.companyId(), sellerId, cycle);
            if (charging.isEmpty()) {
                withoutFee++;
                continue;
            }
            var terms = charging.get().terms();
            LocalDate chargeDate = FeeCycle.chargeDate(cycle, terms.feeBilling());
            if (!FeeCycle.chargeable(cycle, terms.feeBilling(), today)) {
                notYet.add(String.valueOf(sellerId));
                continue;
            }
            boolean posted = ledger.post(actor.companyId(), new NewEntry(sellerId, "MONTHLY_FEE", terms.monthlyFee(),
                    terms.currency(), chargeDate, chargeDate.plusDays(terms.graceDays()), terms.lateInterestMonthlyPercent(),
                    charging.get().assignment().planCode() + " " + cycle, null, cycle.toString(),
                    FeeCycle.key(sellerId, cycle), "Mensualidad " + cycle), actor.userId(), actor.displayName(), now);
            if (posted) {
                created++;
                total = total.add(terms.monthlyFee());
            } else {
                existing++;
            }
        }
        // Almacenamiento de la consignación: solo ciclos cerrados (se cuentan los días completos).
        int storageCreated = 0;
        BigDecimal storageTotal = BigDecimal.ZERO;
        if (consignment != null && cycle.atEndOfMonth().isBefore(today)) {
            for (Long sellerId : ledger.billableSellers(actor.companyId())) {
                Optional<InForce> inForce = AgreedTerms.on(assignments, actor.companyId(), sellerId, cycle.atEndOfMonth());
                BigDecimal rate = inForce.map(t -> t.terms().storageFeePerUnitDay()).orElse(null);
                if (rate == null || rate.signum() <= 0) {
                    continue;
                }
                var terms = inForce.get().terms();
                long unitDays = consignment.unitDays(actor.companyId(), sellerId, cycle.atDay(1), cycle.atEndOfMonth());
                BigDecimal amount = com.essenza.draco.modules.marketplace.domain.consignment.StorageCharge.amount(unitDays, rate,
                        terms.currency());
                if (amount.signum() <= 0) {
                    continue;
                }
                LocalDate chargeDate = cycle.atEndOfMonth();
                boolean posted = ledger.post(actor.companyId(), new NewEntry(sellerId, "STORAGE_FEE", amount, terms.currency(),
                        chargeDate, chargeDate.plusDays(terms.graceDays()), terms.lateInterestMonthlyPercent(),
                        "Almacenamiento " + cycle, null, cycle.toString(), "STORAGE:" + sellerId + ":" + cycle,
                        unitDays + " unidades-día × " + rate.stripTrailingZeros().toPlainString()), actor.userId(),
                        actor.displayName(), now);
                if (posted) {
                    storageCreated++;
                    storageTotal = storageTotal.add(amount);
                }
            }
        }
        return new FeeRunDto(cycle.toString(), created, existing, withoutFee, total, notYet, storageCreated, storageTotal);
    }

    /** Vigencia que cobra el ciclo: la que está en curso en su propio día de cobro. */
    private Optional<InForce> chargingAssignment(long companyId, long sellerId, YearMonth cycle) {
        for (LocalDate candidate : List.of(cycle.atDay(1), cycle.atEndOfMonth())) {
            Optional<InForce> inForce = AgreedTerms.on(assignments, companyId, sellerId, candidate);
            if (inForce.isPresent() && inForce.get().terms().modality().chargesMonthlyFee()
                    && inForce.get().terms().monthlyFee().signum() > 0
                    && FeeCycle.chargeDate(cycle, inForce.get().terms().feeBilling()).equals(candidate)) {
                return inForce;
            }
        }
        return Optional.empty();
    }
}
