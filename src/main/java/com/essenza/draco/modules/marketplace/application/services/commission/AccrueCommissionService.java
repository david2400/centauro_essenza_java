package com.essenza.draco.modules.marketplace.application.services.commission;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.input.commission.AccrueCommissionUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.CommissionStore;
import com.essenza.draco.modules.marketplace.application.output.repository.CommissionStore.CommissionRow;
import com.essenza.draco.modules.marketplace.domain.billing.CommissionRules;
import com.essenza.draco.modules.marketplace.domain.billing.CommissionRules.Status;

/** Devenga una comisión (cada una en su transacción cuando la llama el trabajo diario). */
@Service
@Transactional
public class AccrueCommissionService implements AccrueCommissionUseCase {

    private final CommissionStore commissions;
    private final Clock clock;
    private final CommissionSupport support;

    public AccrueCommissionService(CommissionStore commissions, Clock marketplaceClock, CommissionSupport support) {
        this.commissions = commissions;
        this.clock = marketplaceClock;
        this.support = support;
    }

    @Override
    public boolean accrueOne(long commissionId) {
        Optional<CommissionRow> row = commissions.lockById(commissionId);
        if (row.isEmpty() || row.get().status() != Status.PENDING
                || !CommissionRules.isDue(row.get().accrueOn(), LocalDate.now(clock))) {
            return false;
        }
        support.accrue(row.get(), clock.instant());
        return true;
    }
}
