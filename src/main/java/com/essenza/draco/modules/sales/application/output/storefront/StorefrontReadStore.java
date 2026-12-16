package com.essenza.draco.modules.sales.application.output.storefront;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Lecturas de la tienda pública: productos activos con algo para vender (stock propio en bodegas que venden en
 * línea u ofertas activas de vendedores aprobados de la empresa), sus SKU y opciones, categorías y medios de pago.
 */
public interface StorefrontReadStore {

    record ProductPage(List<Long> ids, long total) {
    }

    /**
     * Filtros del catálogo. {@code like}: patrón ya escapado; {@code minPrice}/{@code maxPrice} se comparan con el
     * "desde" del producto (el menor precio entre la tienda, si tiene unidades, y las ofertas activas). {@code text}: la
     * misma búsqueda sin escapar, para el índice FULLTEXT ({@code null} = se busca solo con {@code like}).
     * {@code brandIds}: varias marcas a la vez (cualquiera de ellas); se suma a {@code brandId}. Usar {@link #brands()}.
     * {@code attributes}: opciones de atributos de la ficha (color, talla…) agrupadas por atributo: el producto debe tener
     * alguna opción de cada atributo pedido (en el producto o en alguna de sus variantes). Vacío = sin ese filtro.
     */
    record SearchFilter(String like, Long categoryId, Long brandId, BigDecimal minPrice, BigDecimal maxPrice, Long sellerId,
                        boolean deals, String condition, Integer minRating, String text, List<Long> brandIds,
                        Map<Long, List<Long>> attributes) {

        public SearchFilter {
            attributes = attributes == null ? Map.of() : attributes;
        }

        public SearchFilter(String like, Long categoryId, Long brandId, BigDecimal minPrice, BigDecimal maxPrice, Long sellerId,
                            boolean deals, String condition, Integer minRating, String text, List<Long> brandIds) {
            this(like, categoryId, brandId, minPrice, maxPrice, sellerId, deals, condition, minRating, text, brandIds, Map.of());
        }

        public SearchFilter(String like, Long categoryId, Long brandId, BigDecimal minPrice, BigDecimal maxPrice, Long sellerId,
                            boolean deals, String condition, Integer minRating, String text) {
            this(like, categoryId, brandId, minPrice, maxPrice, sellerId, deals, condition, minRating, text, null);
        }

        /** ¿Pide opciones de atributos? (el índice de búsqueda no las conoce: esas búsquedas van en vivo). */
        public boolean hasAttributes() {
            return !attributes.isEmpty();
        }

        /** Mismo filtro sin opciones de atributos (base para contar las opciones de cada atributo). */
        public SearchFilter withoutAttributes() {
            return new SearchFilter(like, categoryId, brandId, minPrice, maxPrice, sellerId, deals, condition, minRating, text, brandIds,
                    Map.of());
        }

        /** Marcas pedidas (brandId y brandIds juntas, sin repetir); vacía = todas. */
        public List<Long> brands() {
            java.util.LinkedHashSet<Long> all = new java.util.LinkedHashSet<>();
            if (brandId != null) all.add(brandId);
            if (brandIds != null) brandIds.stream().filter(java.util.Objects::nonNull).forEach(all::add);
            return List.copyOf(all);
        }

        public SearchFilter(String like, Long categoryId, Long brandId, BigDecimal minPrice, BigDecimal maxPrice, Long sellerId,
                            boolean deals, String condition, Integer minRating) {
            this(like, categoryId, brandId, minPrice, maxPrice, sellerId, deals, condition, minRating, null);
        }

        public SearchFilter(String like, Long categoryId, Long brandId, BigDecimal minPrice, BigDecimal maxPrice) {
            this(like, categoryId, brandId, minPrice, maxPrice, null);
        }

        public SearchFilter(String like, Long categoryId, Long brandId, BigDecimal minPrice, BigDecimal maxPrice, Long sellerId) {
            this(like, categoryId, brandId, minPrice, maxPrice, sellerId, false, null, null);
        }

        /** Mismo filtro sin una dimensión (para contar las opciones de esa dimensión dentro de los demás filtros). */
        public SearchFilter without(Facet facet) {
            return switch (facet) {
                case CATEGORY -> new SearchFilter(like, null, brandId, minPrice, maxPrice, sellerId, deals, condition, minRating, text, brandIds,
                        attributes);
                case BRAND -> new SearchFilter(like, categoryId, null, minPrice, maxPrice, sellerId, deals, condition, minRating, text, null,
                        attributes);
                case DEALS -> new SearchFilter(like, categoryId, brandId, minPrice, maxPrice, sellerId, false, condition, minRating, text, brandIds,
                        attributes);
                case CONDITION -> new SearchFilter(like, categoryId, brandId, minPrice, maxPrice, sellerId, deals, null, minRating, text, brandIds,
                        attributes);
                case RATING -> new SearchFilter(like, categoryId, brandId, minPrice, maxPrice, sellerId, deals, condition, null, text, brandIds,
                        attributes);
                case PRICE -> new SearchFilter(like, categoryId, brandId, null, null, sellerId, deals, condition, minRating, text, brandIds,
                        attributes);
            };
        }
    }

    enum Facet { CATEGORY, BRAND, DEALS, CONDITION, RATING, PRICE }

    /** Rango de precio sugerido: {@code min} null = "hasta max"; {@code max} null = "desde min" (ambos inclusive). */
    record PriceRange(BigDecimal min, BigDecimal max, long products) {
    }

    record FacetCount(long id, String name, long products) {
    }

    /** Un atributo filtrable (de tipo opción) con cuántos productos tiene cada opción en la búsqueda actual. */
    record AttributeFacet(long id, String name, List<FacetCount> options) {
    }

    /**
     * Cuántos productos hay por opción de filtro dentro de la búsqueda actual. Cada dimensión se cuenta con los demás
     * filtros aplicados pero sin el suyo (así se ve cuántos habría al cambiar esa opción).
     */
    record Facets(List<FacetCount> categories, List<FacetCount> brands, long deals, Map<String, Long> conditions, long rating4,
                  long rating3, List<PriceRange> prices, List<AttributeFacet> attributes) {

        public Facets {
            attributes = attributes == null ? List.of() : attributes;
        }

        /** Sin atributos (los cuenta aparte el adaptador, solo con una categoría elegida). */
        public Facets(List<FacetCount> categories, List<FacetCount> brands, long deals, Map<String, Long> conditions, long rating4,
                      long rating3, List<PriceRange> prices) {
            this(categories, brands, deals, conditions, rating4, rating3, prices, List.of());
        }

        /** Sin rangos de precio (la consulta en vivo no los calcula). */
        public Facets(List<FacetCount> categories, List<FacetCount> brands, long deals, Map<String, Long> conditions,
                      long rating4, long rating3) {
            this(categories, brands, deals, conditions, rating4, rating3, List.of());
        }

        public Facets withAttributes(List<AttributeFacet> found) {
            return new Facets(categories, brands, deals, conditions, rating4, rating3, prices, found);
        }
    }

    Facets facets(long companyId, String currency, SearchFilter filter);

    /** {@code sort}: NEWEST, NAME, PRICE_ASC, PRICE_DESC, DISCOUNT o RELEVANCE (con texto; sin índice, como NEWEST). */
    ProductPage search(long companyId, String currency, SearchFilter filter, String sort, int offset, int limit);

    default ProductPage search(long companyId, String currency, String like, Long categoryId, String sort, int offset, int limit) {
        return search(companyId, currency, new SearchFilter(like, categoryId, null, null, null), sort, offset, limit);
    }

    Optional<Long> productBySlug(String slugOrId);

    /**
     * Productos que más se compraron junto con este (en el mismo pedido o en la misma compra repartida entre vendedores)
     * desde {@code since}, solo de pedidos pagados (no pendientes ni cancelados) y solo productos que hoy se venden. Cada
     * producto debe aparecer en al menos {@code minBaskets} compras distintas: una sola compra no se muestra (no se
     * deja ver qué llevó un cliente). Ordenados por número de compras.
     */
    default List<Long> boughtTogether(long companyId, String currency, long productId, java.time.LocalDateTime since, int minBaskets,
                                      int limit) {
        return List.of();
    }

    /**
     * Atributo de cada opción pedida, solo de atributos activos de tipo opción (las demás se ignoran). Sirve para agrupar
     * el filtro {@code attr} de la tienda por atributo.
     */
    default Map<Long, Long> optionAttributes(Collection<Long> optionIds) {
        return Map.of();
    }

    record ProductRow(long id, String slug, String name, String description, String imageUrl, String category, String brand,
                      String brandSlug) {

        public ProductRow(long id, String slug, String name, String description, String imageUrl, String category, String brand) {
            this(id, slug, name, description, imageUrl, category, brand, null);
        }
    }

    Map<Long, ProductRow> products(Collection<Long> ids);

    record SkuRow(long skuId, long productId, String code, String name, String imageUrl, boolean isDefault, BigDecimal price,
                  BigDecimal compareAtPrice, long ownAvailable) {
    }

    /** SKU vendibles (activos, producto activo) de los productos. */
    List<SkuRow> skus(Collection<Long> productIds);

    record OfferRow(long offerId, long skuId, String sellerName, BigDecimal price, long available, Integer handlingDays,
                    String condition, Long sellerId) {

        public OfferRow(long offerId, long skuId, String sellerName, BigDecimal price, long available, Integer handlingDays,
                        String condition) {
            this(offerId, skuId, sellerName, price, available, handlingDays, condition, null);
        }
    }

    List<OfferRow> offers(long companyId, String currency, Collection<Long> skuIds);

    /**
     * Conteos para la reputación de vendedores externos de la empresa, con los subpedidos creados desde {@code since}
     * (UTC). Un vendedor sin subpedidos no aparece.
     */
    record ReputationRow(long sellerId, long delivered, long cancelledPaid, long withDeadline, long shippedOnTime, long claimsLost) {
    }

    default Map<Long, ReputationRow> reputations(long companyId, Collection<Long> sellerIds, java.time.LocalDateTime since) {
        return Map.of();
    }

    Map<Long, List<String>> images(Collection<Long> productIds);

    /**
     * Características del producto (módulo product_details). {@code unit}/{@code decimals}: los de la unidad cuando la
     * característica tiene una sola; si tiene varias o ninguna, {@code null}.
     */
    record SpecRow(String name, double value, String unit, Integer decimals) {
    }

    default Map<Long, List<SpecRow>> specs(Collection<Long> productIds) {
        return Map.of();
    }

    record CategoryRow(long id, String name, String slug, int products) {
    }

    List<CategoryRow> categories(long companyId, String currency);

    record BrandRow(long id, String name, int products, String slug) {

        public BrandRow(long id, String name, int products) {
            this(id, name, products, null);
        }
    }

    /** Marcas con productos a la venta. */
    List<BrandRow> brands(long companyId, String currency);

    /** Perfil público de una marca con productos a la venta (por slug o id). */
    record BrandProfileRow(long id, String name, String slug, String description, int products) {
    }

    default Optional<BrandProfileRow> brand(long companyId, String currency, String slugOrId) {
        return Optional.empty();
    }

    /**
     * Perfil público de un vendedor externo APROBADO de la empresa. Solo datos comerciales: nombre comercial, ciudad,
     * descripción, sitio web y desde cuándo vende. Nunca documento, correo, teléfono ni dirección.
     */
    record SellerRow(long id, String name, String city, String description, String website, java.time.LocalDateTime approvedAt,
                     int products) {
    }

    default Optional<SellerRow> seller(long companyId, String currency, long sellerId) {
        return Optional.empty();
    }

    record PaymentOption(long id, String name, String provider) {
    }

    /** Pasarelas en línea activas. */
    List<PaymentOption> gateways();

    /** Línea de una orden. {@code skuId}, {@code offerId} y {@code productSlug}: para "volver a comprar". */
    record LineRow(long orderId, String name, String skuCode, int quantity, BigDecimal unitPrice, BigDecimal total, Long skuId,
                   Long offerId, String productSlug) {

        public LineRow(long orderId, String name, String skuCode, int quantity, BigDecimal unitPrice, BigDecimal total) {
            this(orderId, name, skuCode, quantity, unitPrice, total, null, null, null);
        }
    }

    List<LineRow> orderLines(Collection<Long> orderIds);

    /**
     * Entrega de cada orden para el comprador: retiro en tienda (con la tienda) o envío (con transportadora y guía si ya
     * se despachó).
     */
    record DeliveryRow(long orderId, boolean pickup, String carrier, String trackingNumber, String pickupStore,
                       String pickupAddress, String pickupHours) {
    }

    Map<Long, DeliveryRow> deliveries(Collection<Long> orderIds);

    /** Primera vez que cada orden llegó a cada estado (de order_events). Solo estado y fecha: nunca notas ni actores. */
    record StateRow(long orderId, String state, java.time.Instant at) {
    }

    default Map<Long, List<StateRow>> timelines(Collection<Long> orderIds) {
        return Map.of();
    }

    record SkuRef(long skuId, long productId, Long categoryId, BigDecimal price) {
    }

    /** Producto, categoría y precio propio de los SKU vendibles (para cotizar cupones de la tienda). */
    Map<Long, SkuRef> skuRefs(Collection<Long> skuIds);

    /** Precio de venta propio de cada SKU vendible. */
    Map<Long, BigDecimal> ownPrices(Collection<Long> skuIds);

    /** Precio de cada oferta activa de la empresa en la moneda. */
    Map<Long, BigDecimal> offerPrices(long companyId, String currency, Collection<Long> offerIds);

    /** Link de pago pendiente y vigente de cualquiera de las órdenes. */
    Optional<String> openCheckout(Collection<Long> orderIds, Instant now);
}
