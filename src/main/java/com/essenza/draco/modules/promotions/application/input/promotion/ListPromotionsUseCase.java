package com.essenza.draco.modules.promotions.application.input.promotion;

import java.util.List;

import com.essenza.draco.modules.promotions.application.dto.promotion.PromotionDtos.PromotionDto;

/** Promociones de la empresa con su estado al día. */
public interface ListPromotionsUseCase {

    List<PromotionDto> list();
}
