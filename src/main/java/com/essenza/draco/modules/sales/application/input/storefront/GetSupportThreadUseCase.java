package com.essenza.draco.modules.sales.application.input.storefront;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.PanelThreadDto;

/** Hilo completo de una orden para el panel. */
public interface GetSupportThreadUseCase {

    PanelThreadDto thread(long orderId);
}
