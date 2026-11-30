package com.essenza.draco.modules.sales.application.output.storefront;

/**
 * Índice de lectura del catálogo público: una copia de lo que la búsqueda filtra y ordena, ya calculado. Se reconstruye
 * cada pocos minutos; mientras no esté listo, el catálogo responde con las consultas en vivo.
 */
public interface StorefrontSearchIndex {

    /** ¿Está encendido? ({@code essenza.storefront.search-index.enabled}). */
    boolean enabled();

    /** Reconstruye el índice de la empresa y moneda (idempotente). Devuelve las filas escritas (orientativo). */
    int rebuild(long companyId, String currency);
}
