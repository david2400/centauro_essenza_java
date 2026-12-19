package com.essenza.draco.modules.promotions.application.services.coupon;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.essenza.draco.modules.promotions.application.dto.coupon.CouponDto;
import com.essenza.draco.modules.promotions.application.input.coupon.CalculateCouponDiscountUseCase;

/** Calcula el descuento de un cupón sobre el monto de la orden, con su tope y sin pasarse del total. */
@Service
public class CalculateCouponDiscountService implements CalculateCouponDiscountUseCase {

    @Override
    public BigDecimal calculateDiscount(CouponDto coupon, BigDecimal orderAmount) {
        BigDecimal discount = BigDecimal.ZERO;

        switch (coupon.getDiscountType()) {
            case "PERCENTAGE":
                discount = orderAmount.multiply(coupon.getDiscountValue().divide(BigDecimal.valueOf(100)));
                break;
            case "FIXED_AMOUNT":
                discount = coupon.getDiscountValue();
                break;
            case "FREE_SHIPPING":
                // El descuento de envío gratis se maneja en el módulo de shipping
                discount = BigDecimal.ZERO;
                break;
        }

        // Aplicar límite máximo de descuento si existe
        if (coupon.getMaximumDiscountAmount() != null &&
            discount.compareTo(coupon.getMaximumDiscountAmount()) > 0) {
            discount = coupon.getMaximumDiscountAmount();
        }

        // El descuento no puede ser mayor al monto de la orden
        if (discount.compareTo(orderAmount) > 0) {
            discount = orderAmount;
        }

        return discount;
    }
}
