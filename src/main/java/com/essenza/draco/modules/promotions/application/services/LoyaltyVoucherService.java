package com.essenza.draco.modules.promotions.application.services;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.promotions.application.dto.coupon.CouponDto;
import com.essenza.draco.modules.promotions.application.dto.coupon.CreateCouponDto;
import com.essenza.draco.modules.promotions.application.output.repository.CouponRepository;
import com.essenza.draco.modules.promotions.domain.model.LoyaltyVoucher;

/** Emite, consulta y anula los cupones de canje de puntos ({@link LoyaltyVoucher}). */
@Service
public class LoyaltyVoucherService {

    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int MAX_TRIES = 5;

    private final CouponRepository coupons;
    private final SecureRandom random = new SecureRandom();
    private Clock clock = Clock.systemDefaultZone();

    public LoyaltyVoucherService(CouponRepository coupons) {
        this.coupons = coupons;
    }

    void setClock(Clock clock) {
        this.clock = clock;
    }

    public record VoucherState(String code, BigDecimal amount, BigDecimal minimumOrder, LocalDateTime validUntil,
                               boolean active, boolean used) {
    }

    @Transactional
    public VoucherState issue(BigDecimal amount, int validDays) {
        for (int i = 0; i < MAX_TRIES; i++) {
            String code = code();
            if (coupons.findByCode(code).isPresent()) {
                continue;
            }
            LoyaltyVoucher v = LoyaltyVoucher.of(code, amount, LocalDateTime.now(clock), validDays);
            CouponDto saved = coupons.create(CreateCouponDto.builder()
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
            return state(saved);
        }
        throw new IllegalStateException("No se pudo generar un código de canje único.");
    }

    public Optional<VoucherState> find(String code) {
        if (!LoyaltyVoucher.isVoucherCode(code)) {
            return Optional.empty();
        }
        return coupons.findByCode(code).map(LoyaltyVoucherService::state);
    }

    /** Anula el cupón si nadie lo ha usado. @return false si ya se usó, ya estaba anulado o no existe. */
    @Transactional
    public boolean cancel(String code) {
        return LoyaltyVoucher.isVoucherCode(code) && coupons.deactivateUnused(code);
    }

    private String code() {
        StringBuilder out = new StringBuilder(LoyaltyVoucher.PREFIX);
        for (int i = 0; i < 10; i++) {
            out.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return out.toString();
    }

    private static VoucherState state(CouponDto c) {
        return new VoucherState(c.getCode(), c.getDiscountValue(), c.getMinimumOrderAmount(), c.getValidUntil(),
                Boolean.TRUE.equals(c.getIsActive()), c.getUsageCount() != null && c.getUsageCount() > 0);
    }
}
