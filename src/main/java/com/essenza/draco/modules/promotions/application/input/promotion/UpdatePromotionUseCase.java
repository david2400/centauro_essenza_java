package com.essenza.draco.modules.promotions.application.input.promotion;

import com.essenza.draco.modules.promotions.application.dto.promotion.PromotionDtos.PromotionDto;
import com.essenza.draco.modules.promotions.application.dto.promotion.PromotionDtos.PromotionInput;

/** Edita una promoción automática de la tienda. */
public interface UpdatePromotionUseCase {

    PromotionDto update(long id, PromotionInput input);
}
