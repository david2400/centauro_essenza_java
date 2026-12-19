package com.essenza.draco.modules.promotions.application.services.coupon;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.promotions.application.dto.coupon.CouponDto;
import com.essenza.draco.modules.promotions.application.input.coupon.ValidateCouponUseCase;
import com.essenza.draco.modules.promotions.application.output.repository.CouponRepository;

/** Valida un cupón contra monto, vigencia, usos y aplicabilidad por producto o categoría. */
@Service
@Transactional(readOnly = true)
public class ValidateCouponService implements ValidateCouponUseCase {

    private final CouponRepository couponRepository;

    public ValidateCouponService(CouponRepository couponRepository) {
        this.couponRepository = couponRepository;
    }

    @Override
    public Optional<CouponDto> validateCoupon(String couponCode, BigDecimal orderAmount,
                                            List<Long> productIds, List<Long> categoryIds) {

        Optional<CouponDto> couponOpt = couponRepository.findByCode(couponCode);
        if (couponOpt.isEmpty()) {
            return Optional.empty();
        }

        CouponDto coupon = couponOpt.get();

        if (!coupon.getIsActive()) {
            return Optional.empty();
        }

        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(coupon.getValidFrom()) || now.isAfter(coupon.getValidUntil())) {
            return Optional.empty();
        }

        if (coupon.getUsageLimit() != null && coupon.getUsageCount() >= coupon.getUsageLimit()) {
            return Optional.empty();
        }

        if (coupon.getMinimumOrderAmount() != null &&
            orderAmount.compareTo(coupon.getMinimumOrderAmount()) < 0) {
            return Optional.empty();
        }

        if (!isApplicableToProducts(coupon, productIds)) {
            return Optional.empty();
        }

        if (!isApplicableToCategories(coupon, categoryIds)) {
            return Optional.empty();
        }

        return Optional.of(coupon);
    }

    private boolean isApplicableToProducts(CouponDto coupon, List<Long> productIds) {
        if (coupon.getApplicableProducts() == null && coupon.getExcludedProducts() == null) {
            return true;
        }

        if (coupon.getExcludedProducts() != null) {
            List<String> excludedProducts = Arrays.asList(coupon.getExcludedProducts().split(","));
            for (Long productId : productIds) {
                if (excludedProducts.contains(productId.toString())) {
                    return false;
                }
            }
        }

        if (coupon.getApplicableProducts() != null) {
            List<String> applicableProducts = Arrays.asList(coupon.getApplicableProducts().split(","));
            for (Long productId : productIds) {
                if (applicableProducts.contains(productId.toString())) {
                    return true;
                }
            }
            return false; // No se encontró ningún producto aplicable
        }

        return true;
    }

    private boolean isApplicableToCategories(CouponDto coupon, List<Long> categoryIds) {
        if (coupon.getApplicableCategories() == null && coupon.getExcludedCategories() == null) {
            return true;
        }

        if (coupon.getExcludedCategories() != null) {
            List<String> excludedCategories = Arrays.asList(coupon.getExcludedCategories().split(","));
            for (Long categoryId : categoryIds) {
                if (excludedCategories.contains(categoryId.toString())) {
                    return false;
                }
            }
        }

        if (coupon.getApplicableCategories() != null) {
            List<String> applicableCategories = Arrays.asList(coupon.getApplicableCategories().split(","));
            for (Long categoryId : categoryIds) {
                if (applicableCategories.contains(categoryId.toString())) {
                    return true;
                }
            }
            return false; // No se encontró ninguna categoría aplicable
        }

        return true;
    }
}
