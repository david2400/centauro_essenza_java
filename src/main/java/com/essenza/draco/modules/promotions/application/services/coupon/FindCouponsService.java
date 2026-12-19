package com.essenza.draco.modules.promotions.application.services.coupon;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.promotions.application.dto.coupon.CouponDto;
import java.util.List;
import com.essenza.draco.modules.promotions.application.input.coupon.FindCouponsUseCase;
import com.essenza.draco.modules.promotions.application.output.repository.CouponRepository;

/** FindCouponsUseCase. */
@Service
public class FindCouponsService implements FindCouponsUseCase {

    private final CouponRepository couponRepository;

    public FindCouponsService(CouponRepository couponRepository) {
        this.couponRepository = couponRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CouponDto> findAll() {
        return couponRepository.findAll();
    }
}
