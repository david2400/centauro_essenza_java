package com.essenza.draco.modules.promotions.application.input.promotion;

import com.essenza.draco.modules.promotions.application.dto.promotion.PromotionDtos.PromotionDto;
import com.essenza.draco.modules.promotions.application.dto.promotion.PromotionDtos.PromotionInput;

/** Crea una promoción automática de la tienda. */
public interface CreatePromotionUseCase {

    PromotionDto create(PromotionInput input);
}
