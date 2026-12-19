package com.essenza.draco.modules.sales.application.input.storefront;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ReviewRequest;

/** Calificar un producto comprado desde el enlace privado; entra pendiente de aprobación del panel. */
public interface SubmitStoreReviewUseCase {

    void review(String token, ReviewRequest request, String clientKey);
}
