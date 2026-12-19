package com.essenza.draco.modules.promotions.application.services.loyalty_voucher;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.promotions.application.dto.coupon.CouponDto;
import com.essenza.draco.modules.promotions.application.dto.coupon.CreateCouponDto;
import com.essenza.draco.modules.promotions.application.dto.coupon.VoucherState;
import com.essenza.draco.modules.promotions.application.input.loyalty_voucher.IssueLoyaltyVoucherUseCase;
import com.essenza.draco.modules.promotions.domain.model.LoyaltyVoucher;

/** Emite el cupón personal de canje de puntos de lealtad (un solo uso). */
@Service
@Transactional
public class IssueLoyaltyVoucherService implements IssueLoyaltyVoucherUseCase {

    private final LoyaltyVoucherSupport support;

    public IssueLoyaltyVoucherService(LoyaltyVoucherSupport support) {
        this.support = support;
    }

    @Override
    public VoucherState issue(BigDecimal amount, int validDays) {
        for (int i = 0; i < LoyaltyVoucherSupport.MAX_TRIES; i++) {
            String code = support.code();
            if (support.coupons.findByCode(code).isPresent()) {
                continue;
            }
            LoyaltyVoucher v = LoyaltyVoucher.of(code, amount, LocalDateTime.now(support.clock), validDays);
            CouponDto saved = support.coupons.create(CreateCouponDto.builder()
                    .code(v.code())
                    .name("Canje de puntos")
                    .description("Cupón personal por canje de puntos de lealtad (un solo uso).")
                    .discountType("FIXED_AMOUNT")
                    .discountValue(v.amount())
                    .maximumDiscountAmount(v.amount())
                    .minimumOrderAmount(v.minimumOrder())
                    .usageLimit(1)
                    .validFrom(v.validFrom())
                    .validUntil(v.validUntil())
                    .isActive(true)
                    .isPublic(false)
                    .build());
            return LoyaltyVoucherSupport.state(saved);
        }
        throw new IllegalStateException("No se pudo generar un código de canje único.");
    }
}
