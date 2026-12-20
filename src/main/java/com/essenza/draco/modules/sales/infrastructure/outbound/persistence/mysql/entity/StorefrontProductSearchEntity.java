package com.essenza.draco.modules.sales.infrastructure.outbound.persistence.mysql.entity;

import java.io.Serializable;
import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;

/**
 * Tabla {@code storefront_product_search}: índice de lectura del catálogo público. Una fila por producto a la venta
 * (empresa y moneda) con lo que la búsqueda filtra y ordena ya calculado: "desde", precio antes, descuento,
 * calificación y condiciones disponibles. Así el listado no recalcula stock, ofertas y reseñas fila por fila.
 *
 * <p>La llena {@code StorefrontSearchIndexJdbc} desde las mismas expresiones SQL del catálogo (la fuente de verdad sigue
 * siendo products, product_skus, stock_items, mp_offers y product_reviews) y se puede borrar y reconstruir en cualquier
 * momento. El índice FULLTEXT de {@code search_text} (parser ngram, sin palabras vacías) lo crea {@code SchemaFinisher}.
 * Esta clase solo declara el esquema.
 */
@Getter
@Entity
@IdClass(StorefrontProductSearchEntity.Key.class)
@Table(name = "storefront_product_search",
        indexes = {
        @Index(name = "ix_sps_category_price", columnList = "company_id, currency, category_id, from_price"),
        @Index(name = "ix_sps_brand", columnList = "company_id, currency, brand_id"),
        @Index(name = "ix_sps_price", columnList = "company_id, currency, from_price"),
        @Index(name = "ix_sps_discount", columnList = "company_id, currency, discount"),
        @Index(name = "ix_sps_name", columnList = "company_id, currency, name"),
        @Index(name = "ix_sps_indexed", columnList = "company_id, currency, indexed_at")})
public class StorefrontProductSearchEntity {

    @Id
    @Column(name = "company_id", columnDefinition = "bigint not null")
    private Long companyId;

    @Id
    @Column(name = "currency", columnDefinition = "varchar(3) not null")
    private String currency;

    @Id
    @Column(name = "product_id", columnDefinition = "bigint not null")
    private Long productId;

    @Column(name = "category_id", columnDefinition = "bigint")
    private Long categoryId;

    @Column(name = "brand_id", columnDefinition = "bigint")
    private Long brandId;

    /** Para ordenar por nombre. */
    @Column(name = "name", columnDefinition = "varchar(255) character set utf8mb4 collate utf8mb4_unicode_ci not null")
    private String name;

    /** Nombre, marca, categoría, códigos y nombres de SKU y el comienzo de la descripción (sin distinguir tildes). */
    @Column(name = "search_text", columnDefinition = "text character set utf8mb4 collate utf8mb4_unicode_ci not null")
    private String searchText;

    @Column(name = "from_price", columnDefinition = "decimal(15,2) not null")
    private BigDecimal fromPrice;

    @Column(name = "compare_price", columnDefinition = "decimal(15,2)")
    private BigDecimal comparePrice;

    /** Fracción de descuento (0 a 1); -1 sin oferta. */
    @Column(name = "discount", columnDefinition = "decimal(9,6) not null")
    private BigDecimal discount;

    @Column(name = "deal", columnDefinition = "tinyint not null")
    private Integer deal;

    @Column(name = "rating_avg", columnDefinition = "decimal(4,2)")
    private BigDecimal ratingAvg;

    @Column(name = "has_new", columnDefinition = "tinyint not null")
    private Integer hasNew;

    @Column(name = "has_used", columnDefinition = "tinyint not null")
    private Integer hasUsed;

    @Column(name = "has_refurbished", columnDefinition = "tinyint not null")
    private Integer hasRefurbished;

    /** Corrida que escribió la fila: las que no se tocan en una reconstrucción completa ya no se venden y se borran. */
    @Column(name = "indexed_at", columnDefinition = "datetime(6) not null")
    private java.time.LocalDateTime indexedAt;

    @Getter
    @EqualsAndHashCode
    public static class Key implements Serializable {
        private Long companyId;
        private String currency;
        private Long productId;
    }
}
