package com.essenza.draco.modules.sales.application.input.storefront;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PageDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.SupportThreadDto;

/** Bandeja del panel: conversaciones con compradores, pendientes de respuesta o todas. */
public interface SearchSupportInboxUseCase {

    PageDto<SupportThreadDto> inbox(boolean awaiting, int page);
}
