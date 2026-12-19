package com.essenza.draco.modules.sales.application.input.storefront;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PanelQuestionDto;

/** Responde una pendiente (o corrige la respuesta de una ya respondida). */
public interface AnswerStorefrontQuestionUseCase {

    PanelQuestionDto answer(long id, String text);
}
