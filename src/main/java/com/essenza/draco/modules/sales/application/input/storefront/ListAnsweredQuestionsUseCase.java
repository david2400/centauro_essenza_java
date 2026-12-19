package com.essenza.draco.modules.sales.application.input.storefront;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PageDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.QuestionDto;

/** Preguntas respondidas del producto, la respuesta más reciente primero. */
public interface ListAnsweredQuestionsUseCase {

    PageDto<QuestionDto> answered(String slugOrId, int page);
}
