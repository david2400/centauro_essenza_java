package com.essenza.draco.modules.promotions.application.services.coupon;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.promotions.application.dto.coupon.CreateCouponDto;
import com.essenza.draco.modules.promotions.application.dto.coupon.CouponDto;
import com.essenza.draco.modules.promotions.application.input.coupon.CreateCouponUseCase;
import com.essenza.draco.modules.promotions.application.output.repository.CouponRepository;

/** CreateCouponUseCase. */
@Service
public class CreateCouponService implements CreateCouponUseCase {

    private final CouponRepository couponRepository;

    public CreateCouponService(CouponRepository couponRepository) {
        this.couponRepository = couponRepository;
    }

    @Override
    @Transactional
    public CouponDto create(CreateCouponDto input) {
        return couponRepository.create(input);
    }
}
