package com.essenza.draco.modules.promotions.application.input.coupon;

import java.math.BigDecimal;

import com.essenza.draco.modules.promotions.application.dto.coupon.CouponDto;

/** Calcula el descuento de un cupón sobre el monto de la orden, con su tope y sin pasarse del total. */
public interface CalculateCouponDiscountUseCase {

    BigDecimal calculateDiscount(CouponDto coupon, BigDecimal orderAmount);
}
