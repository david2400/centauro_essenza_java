package com.essenza.draco.modules.marketplace.application.services.commission;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.input.commission.FindDueCommissionsUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.CommissionStore;

/** Comisiones pendientes cuya fecha de devengo ya llegó. */
@Service
public class FindDueCommissionsService implements FindDueCommissionsUseCase {

    private final CommissionStore commissions;
    private final Clock clock;

    public FindDueCommissionsService(CommissionStore commissions, Clock marketplaceClock) {
        this.commissions = commissions;
        this.clock = marketplaceClock;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> dueIds() {
        return commissions.dueIds(LocalDate.now(clock), 500);
    }
}
