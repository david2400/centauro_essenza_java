package com.essenza.draco.modules.sales.application.input.storefront;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.PanelThreadDto;

/** Responde por la tienda (o por el vendedor) y avisa al comprador. */
public interface ReplySupportThreadUseCase {

    PanelThreadDto reply(long orderId, String text);
}
