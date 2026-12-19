package com.essenza.draco.modules.promotions.application.services.coupon;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.promotions.application.dto.coupon.CouponDto;
import java.util.Optional;
import com.essenza.draco.modules.promotions.application.input.coupon.FindCouponByIdUseCase;
import com.essenza.draco.modules.promotions.application.output.repository.CouponRepository;

/** FindCouponByIdUseCase. */
@Service
public class FindCouponByIdService implements FindCouponByIdUseCase {

    private final CouponRepository couponRepository;

    public FindCouponByIdService(CouponRepository couponRepository) {
        this.couponRepository = couponRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CouponDto> findById(Long id) {
        return couponRepository.findById(id);
    }
}
