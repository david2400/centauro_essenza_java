package com.essenza.draco.modules.sales.application.input.storefront;

import java.util.List;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ReviewableDto;

/** Productos de la compra que el comprador puede calificar, con el estado de su reseña. */
public interface ListReviewableProductsUseCase {

    List<ReviewableDto> reviewable(String token, String clientKey);
}
