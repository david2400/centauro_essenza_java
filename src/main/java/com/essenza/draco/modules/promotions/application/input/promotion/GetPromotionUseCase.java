package com.essenza.draco.modules.promotions.application.input.promotion;

import com.essenza.draco.modules.promotions.application.dto.promotion.PromotionDtos.PromotionDto;

/** Detalle de una promoción con su estado al día. */
public interface GetPromotionUseCase {

    PromotionDto get(long id);
}
