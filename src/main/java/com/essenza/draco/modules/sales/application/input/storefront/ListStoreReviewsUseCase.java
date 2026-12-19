package com.essenza.draco.modules.sales.application.input.storefront;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ReviewPageDto;

/** Reseñas aprobadas de un producto (más recientes primero) con su resumen por estrellas. */
public interface ListStoreReviewsUseCase {

    ReviewPageDto reviews(String slugOrId, int page, int size);
}
