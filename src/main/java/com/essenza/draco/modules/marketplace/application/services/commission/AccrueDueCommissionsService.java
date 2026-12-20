package com.essenza.draco.modules.marketplace.application.services.commission;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.BillingDtos.AccrualRunDto;
import com.essenza.draco.modules.marketplace.application.input.commission.AccrueCommissionUseCase;
import com.essenza.draco.modules.marketplace.application.input.commission.AccrueDueCommissionsUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.CommissionStore;
import com.essenza.draco.modules.marketplace.application.output.repository.CommissionStore.CommissionRow;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Devenga ya las comisiones exigibles de la empresa del usuario (exige permiso). */
@Service
@Transactional
public class AccrueDueCommissionsService implements AccrueDueCommissionsUseCase {

    private final CommissionStore commissions;
    private final ActorProvider actors;
    private final Clock clock;
    private final AccrueCommissionUseCase accrueOne;

    public AccrueDueCommissionsService(CommissionStore commissions, ActorProvider actors, Clock marketplaceClock,
                                       AccrueCommissionUseCase accrueOne) {
        this.commissions = commissions;
        this.actors = actors;
        this.clock = marketplaceClock;
        this.accrueOne = accrueOne;
    }

    @Override
    public AccrualRunDto accrueDueNow() {
        RequestActor actor = actors.current().require(MarketplacePermissions.BILLING_MANAGE);
        int accrued = 0;
        for (Long id : commissions.dueIds(LocalDate.now(clock), 500)) {
            Optional<CommissionRow> row = commissions.find(actor.companyId(), id, false);
            if (row.isPresent() && accrueOne.accrueOne(id)) {
                accrued++;
            }
        }
        return new AccrualRunDto(accrued);
    }
}
