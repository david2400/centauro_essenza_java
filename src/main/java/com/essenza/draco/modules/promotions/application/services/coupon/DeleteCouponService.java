package com.essenza.draco.modules.promotions.application.services.coupon;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import com.essenza.draco.modules.promotions.application.input.coupon.DeleteCouponUseCase;
import com.essenza.draco.modules.promotions.application.output.repository.CouponRepository;

/** DeleteCouponUseCase. */
@Service
public class DeleteCouponService implements DeleteCouponUseCase {

    private final CouponRepository couponRepository;

    public DeleteCouponService(CouponRepository couponRepository) {
        this.couponRepository = couponRepository;
    }

    @Override
    @Transactional
    public boolean deleteById(Long id) {
        return couponRepository.deleteById(id);
    }
}
