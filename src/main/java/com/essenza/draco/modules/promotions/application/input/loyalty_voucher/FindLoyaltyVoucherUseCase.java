package com.essenza.draco.modules.promotions.application.input.loyalty_voucher;

import java.util.Optional;

import com.essenza.draco.modules.promotions.application.dto.coupon.VoucherState;

/** Consulta el estado de un cupón de canje por su código. */
public interface FindLoyaltyVoucherUseCase {

    Optional<VoucherState> find(String code);
}
