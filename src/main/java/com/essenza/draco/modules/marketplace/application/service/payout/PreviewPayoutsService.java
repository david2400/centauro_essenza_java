package com.essenza.draco.modules.marketplace.application.service.payout;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.PayeeDto;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.PreviewDto;
import com.essenza.draco.modules.marketplace.application.input.payout.PreviewPayoutsUseCase;
import com.essenza.draco.shared.security.RequestActor;

/** Cuánto se liquidaría hoy a cada vendedor con saldo liberado. */
@Service
public class PreviewPayoutsService implements PreviewPayoutsUseCase {

    private final PayoutSupport support;

    public PreviewPayoutsService(PayoutSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public PreviewDto preview() {
        RequestActor actor = support.view();
        boolean full = actor.has(MarketplacePermissions.BILLING_MANAGE);
        List<PayeeDto> payees = support.payees(actor.companyId(), full);
        BigDecimal owed = payees.stream().map(PayeeDto::owed).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal payable = payees.stream().map(PayeeDto::payable).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new PreviewDto(support.holdDays, support.releasedThrough(), owed, payable, payees);
    }
}
