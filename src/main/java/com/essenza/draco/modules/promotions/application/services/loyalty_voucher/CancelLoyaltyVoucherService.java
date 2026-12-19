package com.essenza.draco.modules.promotions.application.services.loyalty_voucher;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.promotions.application.input.loyalty_voucher.CancelLoyaltyVoucherUseCase;
import com.essenza.draco.modules.promotions.domain.model.LoyaltyVoucher;

/** Anula el cupón si nadie lo ha usado. */
@Service
@Transactional
public class CancelLoyaltyVoucherService implements CancelLoyaltyVoucherUseCase {

    private final LoyaltyVoucherSupport support;

    public CancelLoyaltyVoucherService(LoyaltyVoucherSupport support) {
        this.support = support;
    }

    @Override
    public boolean cancel(String code) {
        return LoyaltyVoucher.isVoucherCode(code) && support.coupons.deactivateUnused(code);
    }
}
