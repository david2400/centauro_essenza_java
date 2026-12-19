package com.essenza.draco.modules.promotions.application.input.loyalty_voucher;

/** Anula el cupón si nadie lo ha usado. @return false si ya se usó, ya estaba anulado o no existe. */
public interface CancelLoyaltyVoucherUseCase {

    boolean cancel(String code);
}
