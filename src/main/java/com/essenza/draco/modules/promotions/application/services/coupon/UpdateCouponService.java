package com.essenza.draco.modules.promotions.application.services.coupon;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.promotions.application.dto.coupon.UpdateCouponDto;
import com.essenza.draco.modules.promotions.application.dto.coupon.CouponDto;
import com.essenza.draco.modules.promotions.application.input.coupon.UpdateCouponUseCase;
import com.essenza.draco.modules.promotions.application.output.repository.CouponRepository;

/** UpdateCouponUseCase. */
@Service
public class UpdateCouponService implements UpdateCouponUseCase {

    private final CouponRepository couponRepository;

    public UpdateCouponService(CouponRepository couponRepository) {
        this.couponRepository = couponRepository;
    }

    @Override
    @Transactional
    public CouponDto update(Long id, UpdateCouponDto input) {
        return couponRepository.update(id, input);
    }
}
