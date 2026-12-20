package com.essenza.draco.modules.promotions.application.services.loyalty_voucher;

import java.security.SecureRandom;
import java.time.Clock;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.promotions.domain.dto.coupon.CouponDto;
import com.essenza.draco.modules.promotions.domain.dto.coupon.VoucherState;
import com.essenza.draco.modules.promotions.application.output.repository.CouponRepository;
import com.essenza.draco.modules.promotions.domain.model.LoyaltyVoucher;

/** Generación de códigos y armado del estado de los cupones de canje de puntos ({@link LoyaltyVoucher}). */
@Service
public class LoyaltyVoucherSupport {

    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    static final int MAX_TRIES = 5;

    final CouponRepository coupons;
    final SecureRandom random = new SecureRandom();
    final Clock clock;

    @Autowired
    public LoyaltyVoucherSupport(CouponRepository coupons) {
        this(coupons, Clock.systemDefaultZone());
    }

    public LoyaltyVoucherSupport(CouponRepository coupons, Clock clock) {
        this.coupons = coupons;
        this.clock = clock;
    }

    String code() {
        StringBuilder out = new StringBuilder(LoyaltyVoucher.PREFIX);
        for (int i = 0; i < 10; i++) {
            out.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return out.toString();
    }

    static VoucherState state(CouponDto c) {
        return new VoucherState(c.getCode(), c.getDiscountValue(), c.getMinimumOrderAmount(), c.getValidUntil(),
                Boolean.TRUE.equals(c.getIsActive()), c.getUsageCount() != null && c.getUsageCount() > 0);
    }
}
