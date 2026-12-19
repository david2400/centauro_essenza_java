package com.essenza.draco.modules.promotions.application.services.loyalty_voucher;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.promotions.application.dto.coupon.VoucherState;
import com.essenza.draco.modules.promotions.application.input.loyalty_voucher.FindLoyaltyVoucherUseCase;
import com.essenza.draco.modules.promotions.domain.model.LoyaltyVoucher;

/** Consulta el estado de un cupón de canje por su código. */
@Service
public class FindLoyaltyVoucherService implements FindLoyaltyVoucherUseCase {

    private final LoyaltyVoucherSupport support;

    public FindLoyaltyVoucherService(LoyaltyVoucherSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<VoucherState> find(String code) {
        if (!LoyaltyVoucher.isVoucherCode(code)) {
            return Optional.empty();
        }
        return support.coupons.findByCode(code).map(LoyaltyVoucherSupport::state);
    }
}
