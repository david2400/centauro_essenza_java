package com.essenza.draco.modules.sales.application.input.storefront;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PageDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PanelQuestionDto;

/** Bandeja del panel: pendientes (las más antiguas primero), respondidas u ocultas. */
public interface SearchQuestionInboxUseCase {

    PageDto<PanelQuestionDto> inbox(String status, int page);
}
