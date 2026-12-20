package com.essenza.draco.modules.sales.application.dto.storefront;

import java.math.BigDecimal;
import java.util.List;

/**
 * Filtros del catálogo tal como llegan de la tienda. {@code deals}: solo con precio rebajado; {@code condition}: NEW,
 * USED o REFURBISHED; {@code minRating}: 1 a 5 (promedio de reseñas aprobadas); {@code brandIds}: varias marcas
 * (cualquiera de ellas), además de {@code brandId}; {@code optionIds}: opciones de atributos de la ficha (alguna de
 * cada atributo).
 */
public record CatalogQuery(String q, Long categoryId, Long brandId, BigDecimal minPrice, BigDecimal maxPrice, Long sellerId,
                           boolean deals, String condition, Integer minRating, List<Long> brandIds, List<Long> optionIds) {

    public CatalogQuery(String q, Long categoryId, Long brandId, BigDecimal minPrice, BigDecimal maxPrice, Long sellerId,
                        boolean deals, String condition, Integer minRating, List<Long> brandIds) {
        this(q, categoryId, brandId, minPrice, maxPrice, sellerId, deals, condition, minRating, brandIds, null);
    }

    public CatalogQuery(String q, Long categoryId, Long brandId, BigDecimal minPrice, BigDecimal maxPrice, Long sellerId,
                        boolean deals, String condition, Integer minRating) {
        this(q, categoryId, brandId, minPrice, maxPrice, sellerId, deals, condition, minRating, null);
    }
}
