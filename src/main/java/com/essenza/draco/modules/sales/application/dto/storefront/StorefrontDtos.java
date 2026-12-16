package com.essenza.draco.modules.sales.application.dto.storefront;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** API pública de la tienda en línea (JSON en snake_case). Nada de costos, proveedores ni existencias exactas. */
public final class StorefrontDtos {

    private StorefrontDtos() {
    }

    public record PaymentOptionDto(Long id, String name, String provider) {
    }

    public record StoreInfoDto(String storeName, String currency, List<PaymentOptionDto> paymentMethods, List<String> docTypes,
                               BigDecimal shippingAmount) {
    }

    /**
     * Opción de envío para el comprador (sale del tarifario de logística). {@code id} se devuelve en el checkout para
     * elegirla; 0 = valor fijo de la tienda (sin tarifario configurado). {@code amount} ya incluye seguro; 0 si
     * {@code free}.
     */
    public record ShippingOptionDto(Long id, Long carrierId, String carrier, BigDecimal amount, boolean free, Integer minDays, Integer maxDays,
                                    java.time.LocalDate deliveryTo) {
    }

    /** {@code available} false = no se envía a ese lugar. Opciones ordenadas por valor y plazo. */
    public record ShippingQuoteDto(boolean available, List<ShippingOptionDto> options) {
    }

    /** Destino (ids del catálogo de parametros) y carrito, para cotizar con su peso real. */
    public record ShippingRequest(Long countryId, Long stateId, Long cityId, String city, String state, List<LineInput> lines) {
    }

    public record CategoryDto(Long id, String name, String slug, int products) {
    }

    /** {@code slug}: para la página pública de la marca (/marca/{slug}); vacío si la marca no tiene. */
    public record BrandDto(Long id, String name, int products, String slug) {
    }

    /** Página pública de una marca. */
    public record BrandProfileDto(Long id, String name, String slug, String description, int products) {
    }

    /**
     * Página pública de un vendedor del marketplace. Solo datos comerciales; {@code website} solo si es https;
     * {@code sinceYear}: año en que fue aprobado para vender.
     */
    public record SellerProfileDto(Long id, String name, String city, String description, String website, Integer sinceYear,
                                   int products, SellerReputationDto reputation) {

        public SellerProfileDto(Long id, String name, String city, String description, String website, Integer sinceYear,
                                int products) {
            this(id, name, city, description, website, sinceYear, products, null);
        }
    }

    /**
     * Reputación del vendedor en el último año. {@code level}: 1 a 5 ({@code null} = vendedor nuevo, pocas ventas);
     * {@code sales}: ventas entregadas redondeadas hacia abajo; los demás son porcentajes ({@code onTime} vacío si aún
     * no hay despachos con fecha límite).
     */
    public record SellerReputationDto(Integer level, long sales, Integer onTime, int cancelled, int claims) {
    }

    /** {@code priceFrom}: el menor precio entre la tienda y los vendedores; {@code sellers}: cuántos lo venden. */
    /**
     * Tarjeta del catálogo. {@code hoverImageUrl}: segunda foto (al pasar el mouse). {@code available}: unidades de la
     * opción más barata (máx. 10, como en la ficha). {@code quickAdd}: si el producto tiene una sola variante, lo
     * necesario para agregarlo al carrito desde la tarjeta (la opción más barata); null si hay que elegir variante.
     * {@code promotion}: la promoción de la tienda que se destaca en la tarjeta (null si no tiene).
     */
    public record ProductCardDto(Long id, String slug, String name, String imageUrl, String category, String brand,
                                 BigDecimal priceFrom, BigDecimal compareAtPrice, int sellers, String hoverImageUrl,
                                 int available, QuickAddDto quickAdd, BigDecimal ratingAverage, long ratingCount,
                                 PromotionBadgeDto promotion) {

        public ProductCardDto(Long id, String slug, String name, String imageUrl, String category, String brand,
                              BigDecimal priceFrom, BigDecimal compareAtPrice, int sellers, String hoverImageUrl,
                              int available, QuickAddDto quickAdd, BigDecimal ratingAverage, long ratingCount) {
            this(id, slug, name, imageUrl, category, brand, priceFrom, compareAtPrice, sellers, hoverImageUrl, available, quickAdd,
                    ratingAverage, ratingCount, null);
        }
    }

    /**
     * Promoción automática de la tienda para mostrar (tarjeta y ficha). Solo aplica a lo que vende la tienda. Según
     * {@code type}: TIMED_PRICE (discountType PERCENT/AMOUNT y discountValue por unidad; {@code promoPrice}: el precio
     * de la tienda con la oferta), BUY_X_PAY_Y (buyQuantity, payQuantity), QUANTITY_DISCOUNT (discountType,
     * discountValue, minQuantity) o PACK (packPrice y {@code packItems}, solo en la ficha). {@code endsAt}: hora de
     * Colombia (vacío = sin fecha de fin).
     */
    public record PromotionBadgeDto(Long id, String name, String type, String discountType, BigDecimal discountValue,
                                    Integer buyQuantity, Integer payQuantity, Integer minQuantity, BigDecimal packPrice,
                                    java.time.LocalDateTime endsAt, BigDecimal promoPrice, List<PackItemDto> packItems) {
    }

    /** Producto de un pack con sus unidades. */
    public record PackItemDto(Long productId, String slug, String name, String imageUrl, int quantity) {
    }

    /** Resumen de reseñas aprobadas: promedio (1 decimal), total y cuántas hay de 5, 4, 3, 2 y 1 estrellas. */
    public record ReviewSummaryDto(BigDecimal average, long count, List<Long> byStars) {
    }

    /**
     * Reseña pública: el autor va como "Ana P." (nunca el correo ni el apellido completo). {@code storeResponse}: respuesta
     * pública de la tienda (se escribe al moderar en el panel).
     */
    public record ReviewDto(long id, String author, int rating, String title, String comment, java.time.LocalDate date,
                            boolean verified, String storeResponse, java.time.LocalDate storeResponseDate) {

        public ReviewDto(long id, String author, int rating, String title, String comment, java.time.LocalDate date, boolean verified) {
            this(id, author, rating, title, comment, date, verified, null, null);
        }
    }

    public record ReviewPageDto(ReviewSummaryDto summary, List<ReviewDto> items, int page, int size, long total) {
    }

    /**
     * Productos de una compra que el comprador puede calificar desde su pedido (solo entregada). {@code status}: estado de
     * su reseña (PENDING, APPROVED, REJECTED) o nulo si aún no la escribe; {@code slug}: para enlazar al producto.
     */
    public record ReviewableDto(long productId, String name, boolean reviewed, String status, String slug) {

        public ReviewableDto(long productId, String name, boolean reviewed) {
            this(productId, name, reviewed, null, null);
        }
    }

    public record ReviewRequest(Long productId, Integer rating, String title, String comment) {
    }

    /** Agregar al carrito desde la tarjeta; el checkout vuelve a validar precio y existencias. */
    public record QuickAddDto(long skuId, Long offerId, String sellerName, BigDecimal price, int available, String skuName) {
    }

    /** Opción de un filtro con cuántos productos tendría la búsqueda actual al elegirla. */
    public record FacetOptionDto(String value, String label, long products) {
    }

    /**
     * Conteos de los filtros del catálogo para la búsqueda actual. Cada grupo se cuenta con los demás filtros aplicados
     * pero sin el suyo. {@code conditions}: NEW, USED, REFURBISHED (solo las que tienen productos). {@code ratings}: 4 y 3
     * (cuatro o más estrellas, tres o más).
     */
    public record FacetsDto(List<FacetOptionDto> categories, List<FacetOptionDto> brands, long deals, List<FacetOptionDto> conditions,
                            List<FacetOptionDto> ratings, List<PriceRangeDto> prices, List<AttributeFacetDto> attributes) {

        public FacetsDto(List<FacetOptionDto> categories, List<FacetOptionDto> brands, long deals, List<FacetOptionDto> conditions,
                         List<FacetOptionDto> ratings, List<PriceRangeDto> prices) {
            this(categories, brands, deals, conditions, ratings, prices, List.of());
        }
    }

    /**
     * Atributo filtrable de la ficha (color, talla…) con sus opciones: {@code value} de cada opción es el id que la tienda
     * manda en {@code attr}. Solo llega con una categoría elegida.
     */
    public record AttributeFacetDto(long id, String name, List<FacetOptionDto> options) {
    }

    /** Rango de precio sugerido: {@code min} null = "hasta max", {@code max} null = "desde min"; ambos inclusive. */
    public record PriceRangeDto(BigDecimal min, BigDecimal max, long products) {
    }

    public record PageDto<T>(List<T> items, int page, int size, long total) {
    }

    /** Sugerencias del buscador mientras se escribe: hasta 5 productos (por relevancia), 3 categorías y 3 marcas. */
    public record SuggestDto(List<ProductCardDto> products, List<CategoryDto> categories, List<BrandDto> brands) {
    }

    /** Listado y conteos de la misma búsqueda en una sola respuesta (una llamada en vez de dos). */
    public record CatalogSearchDto(PageDto<ProductCardDto> products, FacetsDto facets) {
    }

    /** {@code offerId} vacío = lo vende la tienda. {@code available}: hasta 10 (no se publica el número exacto). */
    /** {@code sellerId}: vendedor de la oferta (para enlazar su página); vacío cuando vende la tienda. */
    /** {@code reputation}: del vendedor externo (vacío cuando vende la tienda). */
    public record OptionDto(Long offerId, String sellerName, boolean store, BigDecimal price, int available, Integer handlingDays,
                            String condition, Long sellerId, SellerReputationDto reputation) {

        public OptionDto(Long offerId, String sellerName, boolean store, BigDecimal price, int available, Integer handlingDays,
                         String condition, Long sellerId) {
            this(offerId, sellerName, store, price, available, handlingDays, condition, sellerId, null);
        }

        public OptionDto(Long offerId, String sellerName, boolean store, BigDecimal price, int available, Integer handlingDays,
                         String condition) {
            this(offerId, sellerName, store, price, available, handlingDays, condition, null);
        }
    }

    public record SkuDto(Long skuId, String code, String name, String imageUrl, BigDecimal compareAtPrice, List<OptionDto> options) {
    }

    /** Característica del producto: {@code unit} vacío = valor sin unidad (cantidad, índice). */
    public record SpecDto(String name, BigDecimal value, String unit) {
    }

    public record ProductDetailDto(Long id, String slug, String name, String description, String category, String brand,
                                   List<String> images, List<SkuDto> skus, String brandSlug, List<SpecDto> specs,
                                   List<PromotionBadgeDto> promotions) {

        public ProductDetailDto {
            promotions = promotions == null ? List.of() : promotions;
        }

        public ProductDetailDto(Long id, String slug, String name, String description, String category, String brand,
                                List<String> images, List<SkuDto> skus, String brandSlug, List<SpecDto> specs) {
            this(id, slug, name, description, category, brand, images, skus, brandSlug, specs, List.of());
        }

        public ProductDetailDto(Long id, String slug, String name, String description, String category, String brand,
                                List<String> images, List<SkuDto> skus, String brandSlug) {
            this(id, slug, name, description, category, brand, images, skus, brandSlug, List.of());
        }

        public ProductDetailDto(Long id, String slug, String name, String description, String category, String brand,
                                List<String> images, List<SkuDto> skus) {
            this(id, slug, name, description, category, brand, images, skus, null);
        }
    }

    public record BuyerInput(String name, String docType, String docNumber, String email, String phone) {
    }

    /** Ubicación con los ids del catálogo de parametros (para cotizar) y sus nombres (para la guía y la factura). */
    public record AddressInput(String recipientName, String phone, String address, String addressDetail, String city, String state,
                               String notes, Long countryId, Long stateId, Long cityId, String country) {
    }

    public record LineInput(Long skuId, Long offerId, Integer quantity) {
    }

    /**
     * {@code shippingOptionId}: opción elegida de la cotización (vacío = la más económica). {@code couponCode}: cupón de
     * la tienda (aplica a su subpedido); el descuento lo calcula el servidor.
     */
    public record CheckoutRequest(BuyerInput buyer, AddressInput delivery, List<LineInput> lines, Long paymentMethodId,
                                  Boolean acceptTerms, Long shippingOptionId, String couponCode) {

        public CheckoutRequest(BuyerInput buyer, AddressInput delivery, List<LineInput> lines, Long paymentMethodId,
                               Boolean acceptTerms, Long shippingOptionId) {
            this(buyer, delivery, lines, paymentMethodId, acceptTerms, shippingOptionId, null);
        }
    }

    public record CouponRequest(String code, List<LineInput> lines) {
    }

    /**
     * Vista previa del cupón para el carrito (no reserva el cupón: el checkout lo vuelve a validar).
     * {@code discount}: sobre los productos que vende la tienda; {@code freeShipping}: además descuenta el envío.
     */
    public record CouponQuoteDto(boolean valid, String code, BigDecimal discount, boolean freeShipping, String message) {
    }

    /**
     * Descuentos del carrito antes de pagar: promociones de la tienda (por línea propia) y el cupón, si se escribió. Con
     * una promoción que no se suma con cupones, se queda lo que más le conviene al comprador: {@code couponReplaced} =
     * el cupón es válido pero la promoción da más (no se aplica el cupón). {@code totalDiscount}: promociones + cupón
     * aplicado. El checkout lo vuelve a calcular; nada sale del navegador.
     */
    public record CartQuoteDto(List<LineDiscountDto> lines, List<AppliedPromotionDto> promotions, BigDecimal promotionDiscount,
                               CouponQuoteDto coupon, boolean couponReplaced, BigDecimal totalDiscount) {
    }

    /** Descuento de promociones de una línea propia (por SKU). */
    public record LineDiscountDto(Long skuId, BigDecimal discount) {
    }

    /** Promoción aplicada en el carrito y cuánto descuenta. */
    public record AppliedPromotionDto(Long id, String name, String type, BigDecimal amount) {
    }

    /** {@code token}: secreto del enlace de seguimiento (solo se entrega aquí); {@code checkoutUrl}: pago en la pasarela. */
    public record CheckoutResultDto(String token, String purchaseNumber, BigDecimal total, String checkoutUrl) {
    }

    public record PayRequest(Long paymentMethodId) {
    }

    /** {@code skuId}, {@code offerId} y {@code productSlug}: para "volver a comprar" (el checkout revalida todo). */
    public record LineViewDto(String name, String skuCode, int quantity, BigDecimal unitPrice, BigDecimal total, Long skuId,
                              Long offerId, String productSlug) {

        public LineViewDto(String name, String skuCode, int quantity, BigDecimal unitPrice, BigDecimal total) {
            this(name, skuCode, quantity, unitPrice, total, null, null, null);
        }
    }

    /**
     * Entrega del subpedido: {@code pickup} con la tienda donde se retira, o envío con transportadora y guía (si ya se
     * despachó).
     */
    public record DeliveryViewDto(boolean pickup, String carrier, String trackingNumber, String pickupStore, String pickupAddress,
                                  String pickupHours) {
    }

    /** Un paso del seguimiento: estado de la orden y cuándo llegó a él. */
    public record StepViewDto(String state, Instant at) {
    }

    /** {@code timeline}: estados por los que pasó el subpedido, en orden (sin notas internas ni quién lo cambió). */
    public record SubOrderViewDto(String orderNumber, String sellerName, boolean store, String state, BigDecimal total,
                                  List<LineViewDto> lines, DeliveryViewDto delivery, List<StepViewDto> timeline) {

        public SubOrderViewDto(String orderNumber, String sellerName, boolean store, String state, BigDecimal total,
                               List<LineViewDto> lines, DeliveryViewDto delivery) {
            this(orderNumber, sellerName, store, state, total, lines, delivery, List.of());
        }
    }

    /** {@code checkoutUrl}: link de pago vigente; {@code canPay}: hay saldo y se puede generar uno nuevo. */
    public record OrderViewDto(String purchaseNumber, String status, String currency, BigDecimal total, BigDecimal pendingTotal,
                               Instant createdAt, String customerName, String customerEmail, String checkoutUrl, boolean canPay,
                               List<SubOrderViewDto> subOrders) {
    }

    // ── Preguntas sobre un producto ────────────────────────────────────────

    /** Pregunta respondida (lo único que se publica). Nunca dice quién preguntó ni quién respondió. */
    public record QuestionDto(long id, String question, String answer, Instant askedAt, Instant answeredAt) {
    }

    public record QuestionRequest(String question) {
    }

    /** Bandeja del panel: pregunta con el producto al que se refiere. */
    public record PanelQuestionDto(long id, long productId, String productName, String productSlug, String question, String answer,
                                   String status, Instant askedAt, Instant answeredAt) {
    }

    public record AnswerRequest(String answer) {
    }
}
