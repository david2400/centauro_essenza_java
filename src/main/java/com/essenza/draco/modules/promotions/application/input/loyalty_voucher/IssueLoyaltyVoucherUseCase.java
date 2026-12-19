package com.essenza.draco.modules.promotions.application.input.loyalty_voucher;

import java.math.BigDecimal;

import com.essenza.draco.modules.promotions.application.dto.coupon.VoucherState;

/** Emite el cupón personal de canje de puntos de lealtad (un solo uso). */
public interface IssueLoyaltyVoucherUseCase {

    VoucherState issue(BigDecimal amount, int validDays);
}
