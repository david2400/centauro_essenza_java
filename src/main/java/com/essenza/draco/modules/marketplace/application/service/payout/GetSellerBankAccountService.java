package com.essenza.draco.modules.marketplace.application.service.payout;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.BankAccountDto;
import com.essenza.draco.modules.marketplace.application.input.payout.GetSellerBankAccountUseCase;
import com.essenza.draco.shared.security.RequestActor;

/** Cuenta bancaria de un vendedor (enmascarada sin COMISIONES.GESTIONAR). */
@Service
public class GetSellerBankAccountService implements GetSellerBankAccountUseCase {

    private final PayoutSupport support;

    public GetSellerBankAccountService(PayoutSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public BankAccountDto bankAccount(long sellerId) {
        RequestActor actor = support.view();
        support.requireSeller(actor, sellerId);
        return support.store.bankAccount(actor.companyId(), sellerId)
                .map(stored -> PayoutSupport.dto(stored, actor.has(MarketplacePermissions.BILLING_MANAGE))).orElse(null);
    }
}
