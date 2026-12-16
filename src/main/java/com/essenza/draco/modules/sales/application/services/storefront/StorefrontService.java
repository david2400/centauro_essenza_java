package com.essenza.draco.modules.sales.application.services.storefront;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.order.SaveOrderDetailsDto;
import com.essenza.draco.modules.sales.application.dto.payment.PurchaseCheckoutDto;
import com.essenza.draco.modules.sales.application.dto.payment.StartPurchaseCheckoutDto;
import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.CreatePurchaseRequest;
import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.PurchaseDetailDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.AttributeFacetDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.BrandDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.BuyerInput;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.BrandProfileDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CategoryDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CheckoutRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CheckoutResultDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.AppliedPromotionDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CartQuoteDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CouponQuoteDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.LineDiscountDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PackItemDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PromotionBadgeDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CouponRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.DeliveryViewDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.FacetOptionDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CatalogSearchDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.SuggestDto;
import com.essenza.draco.modules.sales.domain.model.storefront.SearchText;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.FacetsDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PriceRangeDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.LineViewDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.OptionDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.StepViewDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.OrderViewDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PageDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PaymentOptionDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ProductCardDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.QuickAddDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ReviewDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ReviewPageDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ReviewRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ReviewSummaryDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ReviewableDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.SellerProfileDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.SellerReputationDto;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReviewStore;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.QuickAddDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ReviewDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ReviewPageDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ReviewRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ReviewSummaryDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ReviewableDto;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReviewStore;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ProductDetailDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.SkuDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.SpecDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.StoreInfoDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.SubOrderViewDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ShippingOptionDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ShippingQuoteDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ShippingRequest;
import com.essenza.draco.modules.sales.application.output.gateway.PaymentGateway;
import com.essenza.draco.modules.sales.application.output.gateway.PaymentGateways;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontAccessStore;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore;
import com.essenza.draco.modules.sales.domain.model.storefront.ProductSpec;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore.OfferRow;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore.ProductRow;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore.SkuRef;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore.SkuRow;
import com.essenza.draco.modules.sales.application.services.payment.StartPurchaseCheckoutService;
import com.essenza.draco.modules.sales.application.services.purchase.PurchaseService;
import com.essenza.draco.modules.sales.domain.model.order.CouponRule;
import com.essenza.draco.modules.sales.domain.model.payment.GatewayProvider;
import com.essenza.draco.modules.sales.domain.model.order.DiscountType;
import com.essenza.draco.modules.sales.domain.model.order.OrderPricing;
import com.essenza.draco.modules.sales.domain.model.order.OrderRuleViolation;
import com.essenza.draco.modules.sales.domain.model.storefront.RateLimiter;
import com.essenza.draco.modules.sales.domain.model.storefront.SellerReputation;
import com.essenza.draco.modules.sales.domain.model.storefront.StorefrontRules;
import com.essenza.draco.modules.sales.domain.model.storefront.StorefrontRules.Address;
import com.essenza.draco.modules.sales.domain.model.storefront.StorefrontRules.Buyer;
import com.essenza.draco.modules.sales.domain.model.storefront.StorefrontRules.CartLine;
import com.essenza.draco.shared.common.logistics.ShippingQuotes;
import com.essenza.draco.shared.common.promotions.Coupons;
import com.essenza.draco.shared.common.promotions.Coupons.CouponTerms;
import com.essenza.draco.shared.common.promotions.PromotionPricing;
import com.essenza.draco.shared.common.promotions.Promotions;
import com.essenza.draco.shared.common.promotions.Promotions.PromotionRule;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.common.bookings.ServiceProducts;
import com.essenza.draco.shared.security.ActorScope;
import com.essenza.draco.shared.security.RequestActor;

/**
 * Tienda pública (comprador invitado). Vende el catálogo de UNA empresa, fijada en la configuración
 * ({@code essenza.storefront.company-id}); el navegador nunca elige empresa, vendedor ni precio: envía SKU, oferta
 * y cantidad, y el servidor resuelve el resto con las mismas reglas del panel (compra multivendedor y un solo link
 * de pago). La compra se registra a nombre del actor "Tienda en línea" con solo VENTAS.VER/GESTIONAR, y el comprador
 * recibe un enlace privado (secreto de 256 bits; en la base solo su hash) para seguir y pagar su pedido.
 * Apagada por defecto ({@code essenza.storefront.enabled}): responde 404.
 */
@Service
public class StorefrontService {

    static final String ACTOR_ID = "storefront";
    static final String ACTOR_NAME = "Tienda en línea";
    static final int MAX_PAGE = 48;
    /** Vigencia de los cupones: la misma zona que las órdenes del panel. */
    static final ZoneId ZONE = ZoneId.of("America/Bogota");
    /** RELEVANCE: por coincidencia con el texto (con el índice del catálogo); es el orden por defecto cuando hay búsqueda. */
    static final Set<String> SORTS = Set.of("NEWEST", "NAME", "PRICE_ASC", "PRICE_DESC", "DISCOUNT", "RELEVANCE");

    private final StorefrontReadStore read;
    private final StorefrontAccessStore access;
    private final ShippingQuotes shippingQuotes;
    private final PurchaseService purchases;
    private final StartPurchaseCheckoutService checkout;
    private final Clock clock;
    private final boolean enabled;
    private final Long companyId;
    private final String storeName;
    private final String currency;
    private final String returnUrl;
    private final BigDecimal shipping;
    private final RateLimiter checkoutLimiter;
    private final RateLimiter lookupLimiter;
    private final RateLimiter quoteLimiter;
    private final RateLimiter couponLimiter;
    private final RateLimiter reviewLimiter = new RateLimiter(10, Duration.ofHours(1), 10_000);
    private StorefrontReviewStore reviews;
    private Coupons coupons;
    private PaymentGateways gateways;
    private ServiceProducts services;

    @Autowired
    public StorefrontService(StorefrontReadStore read, StorefrontAccessStore access, ShippingQuotes shippingQuotes,
                             PurchaseService purchases, StartPurchaseCheckoutService checkout,
                             @Value("${essenza.storefront.enabled:false}") boolean enabled,
                             @Value("${essenza.storefront.company-id:}") String companyId,
                             @Value("${essenza.storefront.store-name:Tienda en línea}") String storeName,
                             @Value("${essenza.marketplace.catalog-currency:COP}") String currency,
                             @Value("${essenza.storefront.return-url:}") String returnUrl,
                             @Value("${essenza.storefront.shipping-amount:0}") BigDecimal shipping,
                             @Value("${essenza.storefront.checkouts-per-hour:10}") int checkoutsPerHour) {
        this(read, access, shippingQuotes, purchases, checkout, Clock.systemUTC(), enabled, companyId, storeName, currency, returnUrl, shipping,
                checkoutsPerHour);
    }

    public StorefrontService(StorefrontReadStore read, StorefrontAccessStore access, ShippingQuotes shippingQuotes,
                             PurchaseService purchases, StartPurchaseCheckoutService checkout, Clock clock, boolean enabled, String companyId, String storeName,
                             String currency, String returnUrl, BigDecimal shipping, int checkoutsPerHour) {
        this.read = read;
        this.access = access;
        this.shippingQuotes = shippingQuotes;
        this.purchases = purchases;
        this.checkout = checkout;
        this.clock = clock;
        this.companyId = companyId == null || companyId.isBlank() ? null : Long.valueOf(companyId.trim());
        this.storeName = storeName == null || storeName.isBlank() ? ACTOR_NAME : storeName.trim();
        this.currency = currency.trim().toUpperCase(Locale.ROOT);
        this.returnUrl = returnUrl == null || returnUrl.isBlank() ? null : returnUrl.trim();
        if (this.returnUrl != null && !this.returnUrl.matches("https?://[^\\s]+")) {
            throw new IllegalStateException("essenza.storefront.return-url debe ser una URL http(s).");
        }
        // Sin empresa o sin URL de regreso de la tienda no se habilita (el comprador volvería al panel).
        this.enabled = enabled && this.companyId != null && this.returnUrl != null;
        this.shipping = shipping == null || shipping.signum() < 0 ? BigDecimal.ZERO : shipping;
        this.checkoutLimiter = new RateLimiter(Math.max(1, checkoutsPerHour), Duration.ofHours(1), 10_000);
        this.lookupLimiter = new RateLimiter(120, Duration.ofMinutes(10), 10_000);
        this.quoteLimiter = new RateLimiter(300, Duration.ofMinutes(10), 10_000);
        this.couponLimiter = new RateLimiter(30, Duration.ofMinutes(10), 10_000);
    }

    /**
     * Pasarelas del servidor (opcional): la tienda solo ofrece los medios cuya pasarela tiene llaves. Sin esto un medio
     * activo sin llaves aparecería en el pago y fallaría al crear el link.
     */
    /** Servicios con agenda (opcional): se reservan desde su ficha, no desde el carrito. */
    @Autowired(required = false)
    public void setServices(ServiceProducts services) {
        this.services = services;
    }

    @Autowired(required = false)
    public void setGateways(PaymentGateways gateways) {
        this.gateways = gateways;
    }

    /** Reseñas (opcional: sin el adaptador la tienda funciona igual, sin calificaciones). */
    @Autowired(required = false)
    public void setReviews(StorefrontReviewStore reviews) {
        this.reviews = reviews;
    }

    private List<StorefrontReadStore.PaymentOption> payableGateways() {
        List<StorefrontReadStore.PaymentOption> all = read.gateways();
        if (gateways == null) {
            return all;
        }
        return all.stream().filter(g -> GatewayProvider.tryParse(g.provider()).flatMap(gateways::find)
                .map(PaymentGateway::configured).orElse(false)).toList();
    }

    /** Cupones de Promociones (opcional: sin el módulo, la tienda no acepta cupones). */
    @Autowired(required = false)
    public void setCoupons(Coupons coupons) {
        this.coupons = coupons;
    }

    /** Promociones automáticas (opcional: sin el módulo, la tienda vende sin promociones). */
    @Autowired(required = false)
    public void setPromotions(Promotions promotions) {
        this.promotions = promotions;
    }

    private Promotions promotions;
    /** Promociones vigentes en memoria unos segundos: cada tarjeta, ficha y carrito las consulta. */
    static final Duration PROMOTION_CACHE = Duration.ofSeconds(30);
    /** Promociones que se muestran a la vez en una ficha. */
    static final int MAX_BADGES = 4;
    private volatile CachedPromotions promotionCache;

    private record CachedPromotions(long company, Instant at, List<PromotionRule> rules) {
    }

    /** Promociones vigentes de la empresa (lista vacía sin el módulo). El motor vuelve a revisar las fechas. */
    List<PromotionRule> activePromotions(long company) {
        if (promotions == null) {
            return List.of();
        }
        Instant now = clock.instant();
        CachedPromotions cached = promotionCache;
        if (cached != null && cached.company() == company && cached.at().plus(PROMOTION_CACHE).isAfter(now)) {
            return cached.rules();
        }
        List<PromotionRule> rules = List.copyOf(promotions.active(company, nowLocal()));
        promotionCache = new CachedPromotions(company, now, rules);
        return rules;
    }

    private LocalDateTime nowLocal() {
        return LocalDateTime.now(clock.withZone(ZONE));
    }

    /** Categoría de cada producto, desde sus SKU (para las promociones por categoría). */
    private Map<Long, Long> categoriesOf(Map<Long, List<SkuView>> skus) {
        List<Long> skuIds = skus.values().stream().flatMap(List::stream).map(SkuView::skuId).distinct().toList();
        Map<Long, Long> result = new LinkedHashMap<>();
        if (skuIds.isEmpty()) {
            return result;
        }
        read.skuRefs(skuIds).values().forEach(ref -> {
            if (ref.categoryId() != null) {
                result.putIfAbsent(ref.productId(), ref.categoryId());
            }
        });
        return result;
    }

    /**
     * Promociones que se muestran para un producto: solo si la tienda lo vende (no aplican a ofertas de vendedores), la
     * oferta con tiempo primero. {@code withPack}: con los productos de cada pack (en la ficha).
     */
    private List<PromotionBadgeDto> badges(long productId, Long categoryId, List<SkuView> views, List<PromotionRule> rules,
                                           LocalDateTime now, boolean withPack) {
        BigDecimal ownFrom = views.stream().flatMap(v -> v.options().stream()).filter(OptionDto::store).map(OptionDto::price)
                .min(Comparator.naturalOrder()).orElse(null);
        if (ownFrom == null) {
            return List.of();
        }
        List<PromotionRule> matching = rules.stream().filter(r -> r.runningAt(now) && r.covers(productId, categoryId))
                .sorted(Comparator.comparingInt((PromotionRule r) -> Promotions.TYPES.indexOf(r.type())))
                .limit(MAX_BADGES).toList();
        List<Long> packProducts = withPack ? matching.stream().filter(r -> Promotions.PACK.equals(r.type()))
                .flatMap(r -> r.packItems().keySet().stream()).distinct().toList() : List.of();
        Map<Long, ProductRow> packRows = packProducts.isEmpty() ? Map.of() : read.products(packProducts);
        return matching.stream().map(r -> badge(r, ownFrom, packRows)).toList();
    }

    private static PromotionBadgeDto badge(PromotionRule r, BigDecimal ownFrom, Map<Long, ProductRow> packRows) {
        BigDecimal promoPrice = Promotions.TIMED_PRICE.equals(r.type()) ? PromotionPricing.promoPrice(r, ownFrom) : null;
        List<PackItemDto> pack = new ArrayList<>();
        if (Promotions.PACK.equals(r.type())) {
            r.packItems().forEach((product, units) -> {
                ProductRow row = packRows.get(product);
                if (row != null) {
                    pack.add(new PackItemDto(row.id(), row.slug(), row.name(), row.imageUrl(), units));
                }
            });
        }
        return new PromotionBadgeDto(r.id(), r.name(), r.type(), r.discountType(), r.discountValue(), r.buyQuantity(),
                r.payQuantity(), r.minQuantity(), r.packPrice(), r.endsAt(), promoPrice, List.copyOf(pack));
    }

    // ── Catálogo ───────────────────────────────────────────────────────────

    public StoreInfoDto info() {
        long company = company();
        return new StoreInfoDto(storeName, currency, payableGateways().stream()
                .map(g -> new PaymentOptionDto(g.id(), g.name(), g.provider())).toList(),
                StorefrontRules.DOC_TYPES.stream().sorted().toList(), shipping);
    }

    public List<CategoryDto> categories() {
        return read.categories(company(), currency).stream().map(c -> new CategoryDto(c.id(), c.name(), c.slug(), c.products())).toList();
    }

    public List<BrandDto> brands() {
        return read.brands(company(), currency).stream().map(b -> new BrandDto(b.id(), b.name(), b.products(), b.slug())).toList();
    }

    /** Página pública de una marca con productos a la venta. */
    public BrandProfileDto brand(String slugOrId) {
        long company = company();
        if (slugOrId == null || !slugOrId.matches("[A-Za-z0-9-]{1,160}")) {
            throw new NotFoundException("Marca no encontrada.");
        }
        StorefrontReadStore.BrandProfileRow row = read.brand(company, currency, slugOrId)
                .orElseThrow(() -> new NotFoundException("Marca no encontrada."));
        return new BrandProfileDto(row.id(), row.name(), row.slug(), blankToNull(row.description()), row.products());
    }

    /**
     * Página pública de un vendedor: solo externos aprobados de la empresa de la tienda (los demás responden 404, igual
     * que uno que no existe). No expone documento, correo, teléfono ni dirección.
     */
    public SellerProfileDto seller(Long sellerId) {
        long company = company();
        if (sellerId == null || sellerId <= 0) {
            throw new NotFoundException("Vendedor no encontrado.");
        }
        StorefrontReadStore.SellerRow row = read.seller(company, currency, sellerId)
                .orElseThrow(() -> new NotFoundException("Vendedor no encontrado."));
        return new SellerProfileDto(row.id(), row.name(), row.city(), row.description(), StorefrontRules.publicWebsite(row.website()),
                row.approvedAt() == null ? null : row.approvedAt().getYear(), row.products(),
                reputations(company, List.of(row.id())).get(row.id()));
    }

    /** Ventana de la reputación: subpedidos del último año. */
    static final java.time.Duration REPUTATION_WINDOW = java.time.Duration.ofDays(365);

    /** Reputación de cada vendedor (un vendedor sin subpedidos en la ventana queda como nuevo: nivel vacío y 0 ventas). */
    private Map<Long, SellerReputationDto> reputations(long company, java.util.Collection<Long> sellerIds) {
        Map<Long, SellerReputationDto> result = new LinkedHashMap<>();
        if (sellerIds.isEmpty()) {
            return result;
        }
        LocalDateTime since = LocalDateTime.ofInstant(clock.instant().minus(REPUTATION_WINDOW), java.time.ZoneOffset.UTC);
        Map<Long, StorefrontReadStore.ReputationRow> rows = read.reputations(company, sellerIds, since);
        for (Long seller : sellerIds) {
            StorefrontReadStore.ReputationRow r = rows.get(seller);
            SellerReputation rep = r == null ? SellerReputation.of(0, 0, 0, 0, 0)
                    : SellerReputation.of(r.delivered(), r.cancelledPaid(), r.withDeadline(), r.shippedOnTime(), r.claimsLost());
            result.put(seller, new SellerReputationDto(rep.level(), rep.sales(), rep.onTime(), rep.cancelled(), rep.claims()));
        }
        return result;
    }

    /** Opciones de compra con la reputación de su vendedor (solo en la ficha: el listado no la necesita). */
    private List<OptionDto> withReputation(List<OptionDto> options, Map<Long, SellerReputationDto> reputations) {
        return options.stream().map(o -> o.sellerId() == null ? o
                : new OptionDto(o.offerId(), o.sellerName(), o.store(), o.price(), o.available(), o.handlingDays(), o.condition(),
                        o.sellerId(), reputations.get(o.sellerId()))).toList();
    }

    public PageDto<ProductCardDto> search(String q, Long categoryId, String sort, Integer page, Integer size) {
        return search(q, categoryId, null, null, null, sort, page, size);
    }

    /** Catálogo con filtros. {@code minPrice}/{@code maxPrice}: sobre el "desde" del producto, en la moneda de la tienda. */
    public PageDto<ProductCardDto> search(String q, Long categoryId, Long brandId, BigDecimal minPrice, BigDecimal maxPrice,
                                          String sort, Integer page, Integer size) {
        return search(q, categoryId, brandId, minPrice, maxPrice, null, sort, page, size);
    }

    /** Igual, y además {@code sellerId}: solo productos con ofertas a la venta de ese vendedor. */
    public PageDto<ProductCardDto> search(String q, Long categoryId, Long brandId, BigDecimal minPrice, BigDecimal maxPrice,
                                          Long sellerId, String sort, Integer page, Integer size) {
        return search(new CatalogQuery(q, categoryId, brandId, minPrice, maxPrice, sellerId, false, null, null), sort, page, size);
    }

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

    /** Tope de marcas a la vez en un filtro (la URL de la tienda no debería traer más). */
    static final int MAX_BRANDS = 20;
    /** Tope de opciones de atributos a la vez en un filtro. */
    static final int MAX_OPTIONS = 30;

    /** Catálogo con todos los filtros (incluidos ofertas, condición y calificación). */
    public PageDto<ProductCardDto> search(CatalogQuery query, String sort, Integer page, Integer size) {
        long company = company();
        StorefrontReadStore.SearchFilter filter = filter(query);
        int p = page == null || page < 0 ? 0 : Math.min(page, 1000);
        int s = size == null || size <= 0 ? 24 : Math.min(size, MAX_PAGE);
        String order = sort == null || sort.isBlank() ? (filter.like() != null ? "RELEVANCE" : "NEWEST")
                : sort.trim().toUpperCase(Locale.ROOT);
        if (!SORTS.contains(order)) {
            throw new OrderRuleViolation("Orden no válido: " + sort + ".");
        }
        StorefrontReadStore.ProductPage found = read.search(company, currency, filter, order, p * s, s);
        return new PageDto<>(cards(company, found.ids()), p, s, found.total());
    }

    static final int SUGGEST_PRODUCTS = 5;
    static final int SUGGEST_GROUPS = 3;

    /**
     * Sugerencias del buscador: productos por relevancia y las categorías y marcas cuyo nombre contiene el texto (sin
     * tildes), las de más productos primero. Con menos de 2 letras no se busca.
     */
    public SuggestDto suggest(String q) {
        String text = q == null ? "" : q.strip().replaceAll("\\s+", " ");
        if (text.length() > 80) {
            text = text.substring(0, 80);
        }
        if (text.length() < 2) {
            return new SuggestDto(List.of(), List.of(), List.of());
        }
        String needle = SearchText.fold(text);
        List<ProductCardDto> products = search(new CatalogQuery(text, null, null, null, null, null, false, null, null), "RELEVANCE",
                0, SUGGEST_PRODUCTS).items();
        List<CategoryDto> categories = categories().stream().filter(c -> SearchText.fold(c.name()).contains(needle))
                .sorted(java.util.Comparator.comparingInt(CategoryDto::products).reversed()).limit(SUGGEST_GROUPS).toList();
        List<BrandDto> brands = brands().stream().filter(b -> SearchText.fold(b.name()).contains(needle))
                .sorted(java.util.Comparator.comparingInt(BrandDto::products).reversed()).limit(SUGGEST_GROUPS).toList();
        return new SuggestDto(products, categories, brands);
    }

    /** Listado y conteos de la misma búsqueda (la tienda los pide juntos: una llamada en vez de dos). */
    public CatalogSearchDto searchWithFacets(CatalogQuery query, String sort, Integer page, Integer size) {
        return new CatalogSearchDto(search(query, sort, page, size), facets(query));
    }

    /** Conteos de los filtros para la búsqueda actual (los mismos filtros que la búsqueda). */
    public FacetsDto facets(CatalogQuery query) {
        long company = company();
        StorefrontReadStore.Facets f = read.facets(company, currency, filter(query));
        List<FacetOptionDto> conditions = f.conditions().entrySet().stream().filter(e -> e.getValue() > 0)
                .map(e -> new FacetOptionDto(e.getKey(), CONDITION_LABELS.get(e.getKey()), e.getValue())).toList();
        List<FacetOptionDto> ratings = new ArrayList<>();
        if (f.rating4() > 0) {
            ratings.add(new FacetOptionDto("4", "4 estrellas o más", f.rating4()));
        }
        if (f.rating3() > 0) {
            ratings.add(new FacetOptionDto("3", "3 estrellas o más", f.rating3()));
        }
        return new FacetsDto(
                f.categories().stream().map(c -> new FacetOptionDto(String.valueOf(c.id()), c.name(), c.products())).toList(),
                f.brands().stream().map(b -> new FacetOptionDto(String.valueOf(b.id()), b.name(), b.products())).toList(),
                f.deals(), conditions, ratings,
                f.prices().stream().map(r -> new PriceRangeDto(r.min(), r.max(), r.products())).toList(),
                f.attributes().stream().map(a -> new AttributeFacetDto(a.id(), a.name(), a.options().stream()
                        .map(o -> new FacetOptionDto(String.valueOf(o.id()), o.name(), o.products())).toList())).toList());
    }

    static final Map<String, String> CONDITION_LABELS = Map.of("NEW", "Nuevo", "USED", "Usado", "REFURBISHED", "Reacondicionado");

    private StorefrontReadStore.SearchFilter filter(CatalogQuery query) {
        BigDecimal minPrice = query.minPrice();
        BigDecimal maxPrice = query.maxPrice();
        if ((minPrice != null && minPrice.signum() < 0) || (maxPrice != null && maxPrice.signum() < 0)) {
            throw new OrderRuleViolation("El precio no puede ser negativo.");
        }
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new OrderRuleViolation("El precio mínimo no puede ser mayor que el máximo.");
        }
        String condition = query.condition() == null || query.condition().isBlank() ? null
                : query.condition().trim().toUpperCase(Locale.ROOT);
        if (condition != null && !CONDITION_LABELS.containsKey(condition)) {
            throw new OrderRuleViolation("Condición no válida: " + query.condition() + ".");
        }
        Integer minRating = query.minRating();
        if (minRating != null && (minRating < 1 || minRating > 5)) {
            throw new OrderRuleViolation("La calificación mínima va de 1 a 5.");
        }
        if (query.brandIds() != null && query.brandIds().stream().distinct().count() > MAX_BRANDS) {
            throw new OrderRuleViolation("Se pueden elegir hasta " + MAX_BRANDS + " marcas a la vez.");
        }
        // El texto sin escapar va también para el índice FULLTEXT (SearchText toma solo letras y dígitos).
        return new StorefrontReadStore.SearchFilter(StorefrontRules.likePattern(query.q()), query.categoryId(), query.brandId(),
                minPrice, maxPrice, query.sellerId(), query.deals(), condition, minRating, query.q(), query.brandIds(),
                attributeGroups(query.optionIds()));
    }

    /**
     * Opciones pedidas agrupadas por su atributo (en el orden en que llegan). Las que no existen o no son de un atributo
     * de tipo opción se ignoran: un enlace viejo no rompe la búsqueda.
     */
    private Map<Long, List<Long>> attributeGroups(List<Long> optionIds) {
        List<Long> clean = optionIds == null ? List.of()
                : optionIds.stream().filter(id -> id != null && id > 0).distinct().toList();
        if (clean.size() > MAX_OPTIONS) {
            throw new OrderRuleViolation("Se pueden elegir hasta " + MAX_OPTIONS + " opciones a la vez.");
        }
        if (clean.isEmpty()) {
            return Map.of();
        }
        Map<Long, Long> attributeOf = read.optionAttributes(clean);
        Map<Long, List<Long>> groups = new java.util.LinkedHashMap<>();
        for (Long option : clean) {
            Long attribute = attributeOf.get(option);
            if (attribute != null) {
                groups.computeIfAbsent(attribute, k -> new ArrayList<>()).add(option);
            }
        }
        return groups;
    }

    /** Tope de {@link #cards(List)}: una página de favoritos o de vistos recientemente. */
    static final int MAX_CARDS = 60;

    /**
     * Tarjetas de los productos pedidos (favoritos, vistos), en el mismo orden. Los que ya no se venden se omiten, igual
     * que en el catálogo.
     */
    public List<ProductCardDto> cards(List<Long> ids) {
        long company = company();
        List<Long> clean = ids == null ? List.of() : ids.stream().filter(id -> id != null && id > 0).distinct().toList();
        if (clean.size() > MAX_CARDS) {
            throw new OrderRuleViolation("Se pueden pedir hasta " + MAX_CARDS + " productos.");
        }
        return clean.isEmpty() ? List.of() : cards(company, clean);
    }

    /** Tope de "comprados juntos" por ficha. */
    static final int MAX_TOGETHER = 8;
    /** Ventana de pedidos que se miran para "comprados juntos". */
    static final java.time.Duration TOGETHER_WINDOW = java.time.Duration.ofDays(365);
    /** Compras distintas que necesita un producto para salir: con una sola se vería lo que llevó un cliente. */
    static final int MIN_TOGETHER_BASKETS = 2;

    /**
     * "Comprados juntos": lo que más se llevó en las mismas compras pagadas que este producto el último año, como
     * tarjetas. Vacío si todavía no hay suficientes compras (la tienda muestra otra cosa).
     */
    public List<ProductCardDto> boughtTogether(String slugOrId, Integer size) {
        long company = company();
        if (slugOrId == null || !slugOrId.matches("[A-Za-z0-9-]{1,160}")) {
            throw new NotFoundException("Producto no encontrado.");
        }
        long id = read.productBySlug(slugOrId).orElseThrow(() -> new NotFoundException("Producto no encontrado."));
        int limit = size == null || size <= 0 ? 4 : Math.min(size, MAX_TOGETHER);
        LocalDateTime since = LocalDateTime.ofInstant(clock.instant().minus(TOGETHER_WINDOW), java.time.ZoneOffset.UTC);
        List<Long> ids = read.boughtTogether(company, currency, id, since, MIN_TOGETHER_BASKETS, limit);
        return ids.isEmpty() ? List.of() : cards(company, ids);
    }

    private List<ProductCardDto> cards(long company, List<Long> ids) {
        Map<Long, ProductRow> rows = read.products(ids);
        Map<Long, List<SkuView>> skus = skus(company, ids);
        Map<Long, List<String>> images = read.images(ids);
        List<PromotionRule> rules = activePromotions(company);
        Map<Long, Long> categoryOf = rules.isEmpty() ? Map.of() : categoriesOf(skus);
        LocalDateTime now = nowLocal();
        Map<Long, StorefrontReviewStore.Summary> ratings = reviews == null ? Map.of() : reviews.summaries(ids);
        List<ProductCardDto> cards = new ArrayList<>();
        for (Long id : ids) {
            ProductRow row = rows.get(id);
            List<SkuView> views = skus.getOrDefault(id, List.of());
            if (row == null || views.isEmpty()) {
                continue; // ya no se vende (o cambió entre la búsqueda y la lectura)
            }
            BigDecimal from = views.stream().flatMap(v -> v.options().stream()).map(OptionDto::price).min(Comparator.naturalOrder())
                    .orElse(null);
            BigDecimal compareAt = views.stream().map(SkuView::compareAt).filter(c -> c != null && from != null && c.compareTo(from) > 0)
                    .max(Comparator.naturalOrder()).orElse(null);
            int sellers = (int) views.stream().flatMap(v -> v.options().stream()).map(o -> o.store() ? "" : o.sellerName()).distinct().count();
            String image = row.imageUrl() != null ? row.imageUrl()
                    : views.stream().map(SkuView::imageUrl).filter(u -> u != null).findFirst().orElse(null);
            String hover = images.getOrDefault(id, List.of()).stream().filter(u -> !u.equals(image)).findFirst().orElse(null);
            OptionDto cheapest = views.stream().flatMap(v -> v.options().stream()).min(Comparator.comparing(OptionDto::price))
                    .orElse(null);
            QuickAddDto quick = null;
            if (views.size() == 1 && cheapest != null) {
                SkuView only = views.get(0);
                quick = new QuickAddDto(only.skuId(), cheapest.offerId(), cheapest.sellerName(), cheapest.price(),
                        cheapest.available(), only.name());
            }
            PromotionBadgeDto promotion = rules.isEmpty() ? null
                    : badges(id, categoryOf.get(id), views, rules, now, false).stream().findFirst().orElse(null);
            cards.add(new ProductCardDto(row.id(), row.slug(), row.name(), image, row.category(), row.brand(), from, compareAt, sellers,
                    hover, cheapest == null ? 0 : cheapest.available(), quick,
                    ratings.containsKey(id) ? ratings.get(id).average() : null, ratings.containsKey(id) ? ratings.get(id).count() : 0,
                    promotion));
        }
        return cards;
    }

    public ProductDetailDto product(String slugOrId) {
        long company = company();
        if (slugOrId == null || !slugOrId.matches("[A-Za-z0-9-]{1,160}")) {
            throw new NotFoundException("Producto no encontrado.");
        }
        Long id = read.productBySlug(slugOrId).orElseThrow(() -> new NotFoundException("Producto no encontrado."));
        ProductRow row = read.products(List.of(id)).get(id);
        List<SkuView> views = skus(company, List.of(id)).getOrDefault(id, List.of());
        if (row == null || views.isEmpty()) {
            throw new NotFoundException("Este producto no está disponible.");
        }
        List<String> images = new ArrayList<>(read.images(List.of(id)).getOrDefault(id, List.of()));
        if (images.isEmpty() && row.imageUrl() != null) {
            images.add(row.imageUrl());
        }
        Map<Long, SellerReputationDto> reputations = reputations(company, views.stream().flatMap(v -> v.options().stream())
                .map(OptionDto::sellerId).filter(java.util.Objects::nonNull).collect(Collectors.toCollection(java.util.LinkedHashSet::new)));
        List<SpecDto> specs = read.specs(List.of(id)).getOrDefault(id, List.of()).stream()
                .map(s -> ProductSpec.of(s.name(), s.value(), s.unit(), s.decimals()))
                .map(s -> new SpecDto(s.name(), s.value(), s.unit())).toList();
        List<PromotionRule> rules = activePromotions(company);
        List<PromotionBadgeDto> promotionBadges = rules.isEmpty() ? List.of()
                : badges(id, categoriesOf(Map.of(id, views)).get(id), views, rules, nowLocal(), true);
        return new ProductDetailDto(row.id(), row.slug(), row.name(), row.description(), row.category(), row.brand(), images,
                views.stream().map(v -> new SkuDto(v.skuId(), v.code(), v.name(), v.imageUrl(), v.compareAt(),
                        withReputation(v.options(), reputations))).toList(),
                row.brandSlug(), specs, promotionBadges);
    }

    // ── Reseñas ────────────────────────────────────────────────────────────

    static final int REVIEW_PAGE = 10;
    /** Solo quien ya recibió el pedido puede calificar (compra verificada y producto en sus manos). */
    private static final java.util.Set<String> REVIEWABLE = java.util.Set.of("DELIVERED");

    /** Reseñas aprobadas de un producto (más recientes primero) con su resumen por estrellas. */
    public ReviewPageDto reviews(String slugOrId, int page, int size) {
        company();
        if (slugOrId == null || !slugOrId.matches("[A-Za-z0-9-]{1,160}")) {
            throw new NotFoundException("Producto no encontrado.");
        }
        long id = read.productBySlug(slugOrId).orElseThrow(() -> new NotFoundException("Producto no encontrado."));
        int p = Math.max(0, Math.min(page, 500));
        int s = Math.max(1, Math.min(size <= 0 ? REVIEW_PAGE : size, 30));
        if (reviews == null) {
            return new ReviewPageDto(new ReviewSummaryDto(null, 0, List.of(0L, 0L, 0L, 0L, 0L)), List.of(), p, s, 0);
        }
        Map<Integer, Long> stars = reviews.distribution(id);
        long total = stars.values().stream().mapToLong(Long::longValue).sum();
        BigDecimal average = total == 0 ? null : BigDecimal.valueOf(stars.entrySet().stream()
                .mapToLong(e -> e.getKey() * e.getValue()).sum()).divide(BigDecimal.valueOf(total), 1, java.math.RoundingMode.HALF_UP);
        List<Long> byStars = java.util.stream.IntStream.rangeClosed(1, 5).map(i -> 6 - i)
                .mapToObj(star -> stars.getOrDefault(star, 0L)).toList();
        List<ReviewDto> items = reviews.approved(id, p * s, s).stream()
                .map(r -> new ReviewDto(r.id(), StorefrontRules.publicName(r.customerName()), r.rating(), blankToNull(r.title()), r.comment(),
                        r.date() == null ? null : r.date().toLocalDate(), r.verified(), blankToNull(r.storeResponse()),
                        r.storeResponseAt() == null ? null : r.storeResponseAt().toLocalDate()))
                .toList();
        return new ReviewPageDto(new ReviewSummaryDto(average, total, byStars), items, p, s, total);
    }

    /** Productos de la compra que el comprador puede calificar (la compra debe estar entregada), con el estado de su reseña. */
    public List<ReviewableDto> reviewable(String token, String clientKey) {
        long company = company();
        long purchaseId = purchaseOf(token, company, clientKey);
        if (reviews == null || !paidPurchase(company, purchaseId)) {
            return List.of();
        }
        Map<Long, String> products = reviews.purchasedProducts(purchaseId);
        Map<Long, String> statuses = reviews.buyer(purchaseId).map(b -> reviews.reviewStatuses(b.email(), products.keySet()))
                .orElse(Map.of());
        Map<Long, String> slugs = reviews.slugs(products.keySet());
        return products.entrySet().stream().map(e -> new ReviewableDto(e.getKey(), e.getValue(), statuses.containsKey(e.getKey()),
                statuses.get(e.getKey()), slugs.get(e.getKey()))).toList();
    }

    /**
     * Calificar un producto comprado, desde el enlace privado del pedido. Una reseña por producto y comprador; entra
     * pendiente y se publica cuando el panel la aprueba.
     */
    @Transactional
    public void review(String token, ReviewRequest request, String clientKey) {
        long company = company();
        if (!reviewLimiter.tryAcquire(clientKey, clock.instant())) {
            throw new ConflictException("Demasiadas reseñas seguidas. Inténtalo más tarde.");
        }
        long purchaseId = purchaseOf(token, company, clientKey);
        if (reviews == null) {
            throw new OrderRuleViolation("Las reseñas no están disponibles en este momento.");
        }
        if (request == null || request.productId() == null) {
            throw new OrderRuleViolation("Elige el producto que quieres calificar.");
        }
        int rating = request.rating() == null ? 0 : request.rating();
        if (rating < 1 || rating > 5) {
            throw new OrderRuleViolation("La calificación va de 1 a 5 estrellas.");
        }
        String comment = request.comment() == null ? "" : request.comment().strip();
        if (comment.length() < 10 || comment.length() > 2000) {
            throw new OrderRuleViolation("Cuéntanos tu experiencia en al menos 10 caracteres (máximo 2000).");
        }
        String title = blankToNull(request.title() == null ? null : request.title().strip());
        if (title != null && title.length() > 120) {
            throw new OrderRuleViolation("El título puede tener hasta 120 caracteres.");
        }
        if (!paidPurchase(company, purchaseId)) {
            throw new OrderRuleViolation("Podrás calificar tus productos cuando recibas tu pedido.");
        }
        if (!reviews.purchasedProducts(purchaseId).containsKey(request.productId())) {
            throw new NotFoundException("Ese producto no está en tu pedido.");
        }
        StorefrontReviewStore.Buyer buyer = reviews.buyer(purchaseId)
                .orElseThrow(() -> new OrderRuleViolation("No encontramos los datos del comprador de este pedido."));
        if (reviews.reviewedBy(buyer.email(), List.of(request.productId())).contains(request.productId())) {
            throw new ConflictException("Ya calificaste este producto. Gracias por tu opinión.");
        }
        reviews.insert(request.productId(), buyer, rating, title, comment, clock.instant());
    }

    private boolean paidPurchase(long company, long purchaseId) {
        return ActorScope.runAs(actor(company), () -> REVIEWABLE.contains(purchases.get(purchaseId).status()));
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private record SkuView(long skuId, String code, String name, String imageUrl, BigDecimal compareAt, List<OptionDto> options) {
    }

    /** SKU con algo para vender: la tienda (si tiene stock en línea) y las ofertas, de menor a mayor precio. */
    private Map<Long, List<SkuView>> skus(long company, List<Long> productIds) {
        List<SkuRow> rows = read.skus(productIds);
        Map<Long, List<OfferRow>> offers = read.offers(company, currency, rows.stream().map(SkuRow::skuId).toList()).stream()
                .collect(Collectors.groupingBy(OfferRow::skuId, LinkedHashMap::new, Collectors.toList()));
        Map<Long, List<SkuView>> result = new LinkedHashMap<>();
        for (SkuRow sku : rows) {
            List<OptionDto> options = new ArrayList<>();
            if (sku.ownAvailable() > 0 && sku.price() != null && sku.price().signum() > 0) {
                options.add(new OptionDto(null, storeName, true, sku.price(), StorefrontRules.shownAvailable(sku.ownAvailable()), null,
                        "NEW"));
            }
            for (OfferRow offer : offers.getOrDefault(sku.skuId(), List.of())) {
                options.add(new OptionDto(offer.offerId(), offer.sellerName(), false, offer.price(),
                        StorefrontRules.shownAvailable(offer.available()), offer.handlingDays(), offer.condition(), offer.sellerId()));
            }
            if (options.isEmpty()) {
                continue;
            }
            options.sort(Comparator.comparing(OptionDto::price));
            result.computeIfAbsent(sku.productId(), k -> new ArrayList<>())
                    .add(new SkuView(sku.skuId(), sku.code(), sku.name(), sku.imageUrl(), sku.compareAtPrice(), options));
        }
        return result;
    }

    // ── Cupón ──────────────────────────────────────────────────────────────

    /**
     * Vista previa de un cupón para el carrito. Los cupones son de la tienda: aplican solo a lo que ella vende (su
     * subpedido), con las mismas reglas que una orden del panel (vigencia, usos, compra mínima, productos y
     * categorías). No reserva nada; el checkout lo vuelve a validar. Límite propio para no adivinar códigos.
     */
    public CouponQuoteDto coupon(CouponRequest request, String clientKey) {
        company();
        if (!couponLimiter.tryAcquire(clientKey, clock.instant())) {
            throw new ConflictException("Demasiados intentos con cupones. Espera un momento e inténtalo de nuevo.");
        }
        String code = request == null || request.code() == null ? "" : request.code().strip();
        if (code.isEmpty() || code.length() > 50) {
            throw new OrderRuleViolation("Escribe el código del cupón.");
        }
        List<CartLine> lines = StorefrontRules.cart(request.lines() == null ? null : request.lines().stream()
                .map(l -> l == null ? null : new CartLine(l.skuId(), l.offerId(), l.quantity() == null ? 0 : l.quantity())).toList());
        CouponTerms terms = coupons == null ? null : coupons.findByCode(code).orElse(null);
        if (terms == null) {
            return new CouponQuoteDto(false, code, BigDecimal.ZERO, false, "El cupón " + code + " no existe.");
        }
        List<CartLine> own = lines.stream().filter(l -> l.offerId() == null).toList();
        if (own.isEmpty()) {
            return new CouponQuoteDto(false, terms.code(), BigDecimal.ZERO, false,
                    "Los cupones aplican a los productos que vende la tienda; tu carrito no tiene ninguno.");
        }
        Map<Long, SkuRef> refs = read.skuRefs(own.stream().map(CartLine::skuId).distinct().toList());
        List<OrderPricing.PricedLine> priced = new ArrayList<>();
        long lineId = 0;
        for (CartLine line : own) {
            SkuRef ref = refs.get(line.skuId());
            if (ref == null || ref.price() == null) {
                continue; // ya no se vende: el checkout lo rechaza con su mensaje
            }
            priced.add(new OrderPricing.PricedLine(++lineId, ref.productId(), ref.categoryId(),
                    ref.price().multiply(BigDecimal.valueOf(line.quantity()))));
        }
        CouponRule rule = new CouponRule(terms.id(), terms.code(), terms.discountType(),
                terms.discountValue() == null ? BigDecimal.ZERO : terms.discountValue(), terms.maximumDiscount(), terms.minimumOrder(),
                terms.validFrom(), terms.validUntil(), terms.active(), terms.usageLimit(), terms.usageCount(), terms.products(),
                terms.excludedProducts(), terms.categories(), terms.excludedCategories());
        try {
            OrderPricing.Result result = OrderPricing.price(priced, DiscountType.COUPON, null, rule, false, BigDecimal.ZERO,
                    LocalDateTime.now(clock.withZone(ZONE)));
            return new CouponQuoteDto(true, terms.code(), result.discountAmount(), rule.freeShipping(), null);
        } catch (OrderRuleViolation e) {
            return new CouponQuoteDto(false, terms.code(), BigDecimal.ZERO, false, e.getMessage());
        }
    }

    // ── Promociones ────────────────────────────────────────────────────────

    /**
     * Descuentos del carrito antes de pagar: promociones de la tienda y, si se escribió, el cupón (mismo cálculo que el
     * checkout). Con un código pasa además por el límite de cupones, para no adivinarlos.
     */
    public CartQuoteDto quote(CouponRequest request, String clientKey) {
        long company = company();
        if (!quoteLimiter.tryAcquire(clientKey, clock.instant())) {
            throw new ConflictException("Demasiadas consultas. Espera un momento e inténtalo de nuevo.");
        }
        if (request == null) {
            throw new OrderRuleViolation("Falta el carrito.");
        }
        String code = request.code() == null || request.code().isBlank() ? null : request.code().strip();
        if (code != null) {
            if (code.length() > 50) {
                throw new OrderRuleViolation("El código del cupón no es válido.");
            }
            if (!couponLimiter.tryAcquire(clientKey, clock.instant())) {
                throw new ConflictException("Demasiados intentos con cupones. Espera un momento e inténtalo de nuevo.");
            }
        }
        List<CartLine> lines = StorefrontRules.cart(request.lines() == null ? null : request.lines().stream()
                .map(l -> l == null ? null : new CartLine(l.skuId(), l.offerId(), l.quantity() == null ? 0 : l.quantity())).toList());
        DiscountPlan plan = plan(company, lines, code);
        BigDecimal couponApplied = plan.coupon() != null && plan.coupon().valid() && !plan.couponReplaced()
                ? plan.coupon().discount() : BigDecimal.ZERO;
        return new CartQuoteDto(
                plan.promotions().lineDiscounts().entrySet().stream().filter(e -> e.getValue().signum() > 0)
                        .map(e -> new LineDiscountDto(e.getKey(), e.getValue())).toList(),
                plan.promotions().applied().stream().map(a -> new AppliedPromotionDto(a.promotionId(), a.name(), a.type(), a.amount()))
                        .toList(),
                plan.promotions().total(), plan.coupon(), plan.couponReplaced(), plan.promotions().total().add(couponApplied));
    }

    /**
     * Promociones aplicadas a las líneas propias, el cupón evaluado y el código que va a la orden ({@code couponCode}
     * vacío si el cupón quedó fuera porque la promoción da más).
     */
    record DiscountPlan(PromotionPricing.Result promotions, CouponQuoteDto coupon, boolean couponReplaced, String couponCode) {
    }

    /**
     * Promociones y cupón de un carrito. Las promociones combinables se suman con el cupón; si alguna no lo es, el
     * comprador recibe lo que más le convenga: todas las promociones, o las combinables más el cupón.
     */
    DiscountPlan plan(long company, List<CartLine> lines, String code) {
        List<PromotionPricing.Item> items = new ArrayList<>();
        List<CartLine> own = lines.stream().filter(l -> l.offerId() == null).toList();
        if (!own.isEmpty()) {
            Map<Long, SkuRef> refs = read.skuRefs(own.stream().map(CartLine::skuId).distinct().toList());
            for (CartLine line : own) {
                SkuRef ref = refs.get(line.skuId());
                if (ref != null && ref.price() != null) {
                    items.add(new PromotionPricing.Item(line.skuId(), ref.productId(), ref.categoryId(), ref.price(), line.quantity()));
                }
            }
        }
        LocalDateTime now = nowLocal();
        List<PromotionRule> rules = items.isEmpty() ? List.of() : activePromotions(company);
        PromotionPricing.Result all = PromotionPricing.apply(items, rules, now, false);
        if (code == null) {
            return new DiscountPlan(all, null, false, null);
        }
        PromotionPricing.Result combinable = all.combinable() ? all : PromotionPricing.apply(items, rules, now, true);
        CouponQuoteDto coupon = couponOn(code, items, combinable, now);
        if (!coupon.valid()) {
            return new DiscountPlan(all, coupon, false, code); // la orden lo rechaza con su mensaje, como siempre
        }
        if (all.total().compareTo(combinable.total().add(coupon.discount())) > 0) {
            return new DiscountPlan(all, new CouponQuoteDto(true, coupon.code(), coupon.discount(), coupon.freeShipping(),
                    "La promoción te da más descuento que el cupón: se aplica la promoción."), true, null);
        }
        return new DiscountPlan(combinable, coupon, false, code);
    }

    /** El cupón sobre las líneas propias ya descontadas por las promociones (mismas reglas que la orden). */
    private CouponQuoteDto couponOn(String code, List<PromotionPricing.Item> items, PromotionPricing.Result promotions,
                                    LocalDateTime now) {
        CouponTerms terms = coupons == null ? null : coupons.findByCode(code).orElse(null);
        if (terms == null) {
            return new CouponQuoteDto(false, code, BigDecimal.ZERO, false, "El cupón " + code + " no existe.");
        }
        if (items.isEmpty()) {
            return new CouponQuoteDto(false, terms.code(), BigDecimal.ZERO, false,
                    "Los cupones aplican a los productos que vende la tienda; tu carrito no tiene ninguno.");
        }
        List<OrderPricing.PricedLine> priced = new ArrayList<>();
        long lineId = 0;
        for (PromotionPricing.Item item : items) {
            priced.add(new OrderPricing.PricedLine(++lineId, item.productId(), item.categoryId(),
                    item.unitPrice().multiply(BigDecimal.valueOf(item.quantity())).subtract(promotions.discountOf(item.key()))));
        }
        CouponRule rule = new CouponRule(terms.id(), terms.code(), terms.discountType(),
                terms.discountValue() == null ? BigDecimal.ZERO : terms.discountValue(), terms.maximumDiscount(), terms.minimumOrder(),
                terms.validFrom(), terms.validUntil(), terms.active(), terms.usageLimit(), terms.usageCount(), terms.products(),
                terms.excludedProducts(), terms.categories(), terms.excludedCategories());
        try {
            OrderPricing.Result result = OrderPricing.price(priced, DiscountType.COUPON, null, rule, false, BigDecimal.ZERO, now);
            return new CouponQuoteDto(true, terms.code(), result.discountAmount(), rule.freeShipping(), null);
        } catch (OrderRuleViolation e) {
            return new CouponQuoteDto(false, terms.code(), BigDecimal.ZERO, false, e.getMessage());
        }
    }

    /** El descuento, o null si es cero (la línea va sin descuento, como antes). */
    private static BigDecimal positive(BigDecimal amount) {
        return amount == null || amount.signum() <= 0 ? null : amount;
    }

    /** Nota interna de la orden con las promociones aplicadas (para el panel). */
    static String promotionNote(PromotionPricing.Result promotions) {
        String base = "Compra en la tienda en línea.";
        if (promotions.applied().isEmpty()) {
            return base;
        }
        String list = promotions.applied().stream().map(a -> a.name() + " (−" + a.amount().toPlainString() + ")")
                .collect(Collectors.joining(", "));
        String note = base + " Promociones: " + list + ".";
        return note.length() > 500 ? note.substring(0, 497) + "..." : note;
    }

    // ── Envío ──────────────────────────────────────────────────────────────

    /**
     * Opciones de envío para el destino y el carrito (peso y medidas del catálogo, envío gratis según los precios
     * vigentes). Solo para mostrarlas antes de pagar: el checkout vuelve a cotizar y nunca toma el valor del navegador.
     */
    public ShippingQuoteDto shipping(ShippingRequest request, String clientKey) {
        long company = company();
        if (!quoteLimiter.tryAcquire(clientKey, clock.instant())) {
            throw new ConflictException("Demasiadas consultas. Espera un momento e inténtalo de nuevo.");
        }
        if (request == null) {
            throw new OrderRuleViolation("Faltan el destino y el carrito.");
        }
        List<CartLine> lines = StorefrontRules.cart(request.lines() == null ? null : request.lines().stream()
                .map(l -> l == null ? null : new CartLine(l.skuId(), l.offerId(), l.quantity() == null ? 0 : l.quantity())).toList());
        List<ShippingOptionDto> options = shippingOptions(company, request.countryId(), request.stateId(), request.cityId(),
                label(request.city(), request.state()), lines);
        return new ShippingQuoteDto(!options.isEmpty(), options);
    }

    /**
     * Cotiza con el tarifario de logística. Si la empresa aún no tiene tarifario, rige el valor fijo de la
     * configuración ({@code essenza.storefront.shipping-amount}); con tarifario, lista vacía = sin cobertura.
     */
    List<ShippingOptionDto> shippingOptions(long company, Long countryId, Long stateId, Long cityId, String label, List<CartLine> lines) {
        if (countryId == null || stateId == null || cityId == null) {
            throw new OrderRuleViolation("Elige el departamento y la ciudad de entrega.");
        }
        if (!shippingQuotes.hasTariff(company)) {
            return List.of(new ShippingOptionDto(0L, null, null, shipping, shipping.signum() == 0, null, null, null));
        }
        BigDecimal subtotal = estimate(company, lines);
        ShippingQuotes.QuoteResult result = shippingQuotes.quote(company, new ShippingQuotes.QuoteRequest(null, countryId, stateId,
                cityId, label, lines.stream().map(l -> new ShippingQuotes.Item(l.skuId(), null, l.quantity())).toList(), subtotal,
                subtotal, null, null));
        return result.options().stream().map(o -> new ShippingOptionDto(o.rateCardId(), o.carrierId(), o.carrierName(), o.total(), o.free(),
                o.minDays(), o.maxDays(), o.deliveryTo())).toList();
    }

    private static String label(String city, String state) {
        String c = city == null ? "" : city.trim();
        String s = state == null ? "" : state.trim();
        String joined = c.isEmpty() ? s : s.isEmpty() ? c : c + ", " + s;
        return joined.isEmpty() ? null : joined.substring(0, Math.min(joined.length(), 250));
    }

    /** Subtotal de referencia con los precios vigentes (solo para decidir el envío gratis). */
    BigDecimal estimate(long company, List<CartLine> lines) {
        Map<Long, BigDecimal> own = read.ownPrices(lines.stream().filter(l -> l.offerId() == null).map(CartLine::skuId).toList());
        Map<Long, BigDecimal> offered = read.offerPrices(company, currency,
                lines.stream().filter(l -> l.offerId() != null).map(CartLine::offerId).toList());
        BigDecimal total = BigDecimal.ZERO;
        for (CartLine line : lines) {
            BigDecimal price = line.offerId() == null ? own.get(line.skuId()) : offered.get(line.offerId());
            if (price != null) {
                total = total.add(price.multiply(BigDecimal.valueOf(line.quantity())));
            }
        }
        return total;
    }

    // ── Compra ─────────────────────────────────────────────────────────────

    /**
     * Crea la compra (un subpedido por vendedor, reserva stock u ofertas), el enlace de seguimiento y el link de pago,
     * todo en una transacción: si algo falla no queda nada a medias.
     */
    @Transactional
    public CheckoutResultDto checkout(CheckoutRequest request, String clientKey) {
        long company = company();
        if (!checkoutLimiter.tryAcquire(clientKey, clock.instant())) {
            throw new ConflictException("Demasiados intentos de compra. Espera un momento e inténtalo de nuevo.");
        }
        if (request == null) {
            throw new OrderRuleViolation("Faltan los datos de la compra.");
        }
        if (!Boolean.TRUE.equals(request.acceptTerms())) {
            throw new OrderRuleViolation("Debes aceptar los términos y la política de datos.");
        }
        Buyer buyer = buyer(request.buyer());
        Address address = StorefrontRules.address(request.delivery() == null ? null : new Address(request.delivery().recipientName(),
                request.delivery().phone(), request.delivery().address(), request.delivery().addressDetail(), request.delivery().city(),
                request.delivery().state(), request.delivery().notes()), buyer.name(), buyer.phone());
        List<CartLine> lines = StorefrontRules.cart(request.lines() == null ? null : request.lines().stream()
                .map(l -> l == null ? null : new CartLine(l.skuId(), l.offerId(), l.quantity() == null ? 0 : l.quantity())).toList());
        rejectServices(lines);
        Long method = gateway(request.paymentMethodId());
        var delivery = request.delivery();
        List<ShippingOptionDto> options = shippingOptions(company, delivery.countryId(), delivery.stateId(), delivery.cityId(),
                label(address.city(), address.state()), lines);
        if (options.isEmpty()) {
            throw new OrderRuleViolation("Por ahora no hacemos envíos a " + address.city() + ".");
        }
        // Se vuelve a cotizar aquí: el valor del envío nunca sale del navegador, solo la opción elegida.
        ShippingOptionDto shippingOption = request.shippingOptionId() == null ? options.get(0) : options.stream()
                .filter(o -> o.id().equals(request.shippingOptionId())).findFirst()
                .orElseThrow(() -> new ConflictException("La opción de envío elegida ya no está disponible. Revisa el envío e inténtalo de nuevo."));
        Long carrierId = shippingOption.carrierId();

        // Promociones y cupón: se recalculan aquí (nada sale del navegador) y van como descuento de cada línea propia.
        DiscountPlan discounts = plan(company, lines,
                request.couponCode() == null || request.couponCode().isBlank() ? null : request.couponCode().strip());
        SaveOrderDetailsDto details = onlineOrder(customer(buyer, address.address(), address.city()),
                new SaveOrderDetailsDto.Delivery("SHIPPING", null, address.recipientName(), address.phone(), address.address(),
                        address.addressDetail(), delivery.countryId(), delivery.stateId(), delivery.cityId(),
                        delivery.country() == null || delivery.country().isBlank() ? "Colombia" : delivery.country().trim(),
                        address.state(), address.city(), null, address.notes(), carrierId, shippingOption.amount(),
                        shippingOption.deliveryTo()),
                couponOf(discounts.couponCode()), address.notes(), promotionNote(discounts.promotions()));
        CreatePurchaseRequest create = new CreatePurchaseRequest(details,
                lines.stream().map(l -> new CreatePurchaseRequest.Line(l.skuId(), l.offerId(), l.quantity(),
                        l.offerId() == null ? positive(discounts.promotions().discountOf(l.skuId())) : null)).toList());

        return open(company, buyer, create, method).result();
    }

    /** Compra abierta en la tienda: lo que recibe el comprador y la compra creada. */
    public record PlacedOrder(CheckoutResultDto result, PurchaseDetailDto purchase) {
    }

    /**
     * Compra armada por otro flujo de la tienda (p. ej. reservar un servicio): pasa por el mismo límite de intentos,
     * términos, validación del comprador y medio de pago que el carrito, y deja el enlace privado y el link de pago.
     * {@code order} recibe el comprador validado y devuelve la compra a crear.
     */
    @Transactional
    public PlacedOrder place(BuyerInput buyerInput, Boolean acceptTerms, Long paymentMethodId, String clientKey,
                             Function<Buyer, CreatePurchaseRequest> order) {
        long company = company();
        if (!checkoutLimiter.tryAcquire(clientKey, clock.instant())) {
            throw new ConflictException("Demasiados intentos de compra. Espera un momento e inténtalo de nuevo.");
        }
        if (!Boolean.TRUE.equals(acceptTerms)) {
            throw new OrderRuleViolation("Debes aceptar los términos y la política de datos.");
        }
        Buyer buyer = buyer(buyerInput);
        Long method = gateway(paymentMethodId);
        return open(company, buyer, order.apply(buyer), method);
    }

    /** Cliente de la orden a partir del comprador validado (NIT = empresa). */
    public static SaveOrderDetailsDto.Customer customer(Buyer buyer, String billingAddress, String billingCity) {
        return new SaveOrderDetailsDto.Customer(null, "NIT".equals(buyer.docType()) ? "COMPANY" : "PERSON", buyer.docType(),
                buyer.docNumber(), buyer.name(), buyer.email(), buyer.phone(), billingAddress, billingCity);
    }

    /** Cabecera de una orden de la tienda en línea: canal ONLINE, a nombre del actor "Tienda en línea". */
    public static SaveOrderDetailsDto onlineOrder(SaveOrderDetailsDto.Customer customer, SaveOrderDetailsDto.Delivery delivery,
                                                  SaveOrderDetailsDto.Discount discount, String customerNotes) {
        return onlineOrder(customer, delivery, discount, customerNotes, "Compra en la tienda en línea.");
    }

    /** Igual, con la nota interna indicada (p. ej. con las promociones aplicadas). */
    public static SaveOrderDetailsDto onlineOrder(SaveOrderDetailsDto.Customer customer, SaveOrderDetailsDto.Delivery delivery,
                                                  SaveOrderDetailsDto.Discount discount, String customerNotes, String internalNotes) {
        return new SaveOrderDetailsDto(customer, delivery, discount, "ONLINE", null, null, null, null, null, internalNotes,
                customerNotes, ACTOR_NAME);
    }

    /** Crea la compra, el enlace privado (solo su hash en la base) y el link de pago, a nombre de la tienda. */
    private PlacedOrder open(long company, Buyer buyer, CreatePurchaseRequest create, Long method) {
        return ActorScope.runAs(actor(company), () -> {
            PurchaseDetailDto purchase = purchases.create(create);
            String token = StorefrontRules.newToken();
            access.insert(purchase.id(), company, StorefrontRules.hash(token), buyer.email(), clock.instant());
            PurchaseCheckoutDto link = checkout.start(purchase.id(), new StartPurchaseCheckoutDto(method, buyer.email(),
                    returnUrl(token)));
            return new PlacedOrder(new CheckoutResultDto(token, purchase.number(), link.amount(), link.checkoutUrl()), purchase);
        });
    }

    private static Buyer buyer(BuyerInput b) {
        return StorefrontRules.buyer(b == null ? null : new Buyer(b.name(), b.docType(), b.docNumber(), b.email(), b.phone()));
    }

    /** Los servicios se reservan con fecha y hora desde su ficha, no desde el carrito. */
    private void rejectServices(List<CartLine> lines) {
        if (services != null
                && !services.serviceSkus(lines.stream().map(CartLine::skuId).filter(Objects::nonNull).toList()).isEmpty()) {
            throw new OrderRuleViolation("Los servicios se reservan desde su ficha, eligiendo fecha y hora.");
        }
    }

    /** Cupón del checkout: va con el subpedido de la tienda (Ventas lo valida y lo descuenta al crear la orden). */
    private SaveOrderDetailsDto.Discount couponOf(String code) {
        if (code == null || code.isBlank()) {
            return null;
        }
        String clean = code.strip();
        if (clean.length() > 50) {
            throw new OrderRuleViolation("El código del cupón no es válido.");
        }
        return new SaveOrderDetailsDto.Discount("COUPON", null, clean);
    }

    /** Estado del pedido por el enlace privado. */
    @Transactional(readOnly = true)
    public OrderViewDto order(String token, String clientKey) {
        long company = company();
        long purchaseId = purchaseOf(token, company, clientKey);
        return ActorScope.runAs(actor(company), () -> view(purchases.get(purchaseId)));
    }

    /** Nuevo link de pago por el saldo (el anterior venció o falló). */
    @Transactional
    public OrderViewDto pay(String token, Long paymentMethodId, String clientKey) {
        long company = company();
        long purchaseId = purchaseOf(token, company, clientKey);
        if (!checkoutLimiter.tryAcquire(clientKey, clock.instant())) {
            throw new ConflictException("Demasiados intentos. Espera un momento e inténtalo de nuevo.");
        }
        Long method = gateway(paymentMethodId);
        return ActorScope.runAs(actor(company), () -> {
            PurchaseDetailDto purchase = purchases.get(purchaseId);
            checkout.start(purchaseId, new StartPurchaseCheckoutDto(method, purchase.customerEmail(), returnUrl(token)));
            return view(purchases.get(purchaseId));
        });
    }

    private OrderViewDto view(PurchaseDetailDto p) {
        List<Long> orderIds = p.subOrders().stream().map(s -> s.orderId()).toList();
        Map<Long, List<LineViewDto>> lines = read.orderLines(orderIds).stream().collect(Collectors.groupingBy(
                StorefrontReadStore.LineRow::orderId, LinkedHashMap::new, Collectors.mapping(
                        l -> new LineViewDto(l.name(), l.skuCode(), l.quantity(), l.unitPrice(), l.total(), l.skuId(), l.offerId(),
                                l.productSlug()), Collectors.toList())));
        Map<Long, StorefrontReadStore.DeliveryRow> deliveries = read.deliveries(orderIds);
        Map<Long, List<StorefrontReadStore.StateRow>> timelines = read.timelines(orderIds);
        boolean owed = p.pendingTotal() != null && p.pendingTotal().signum() > 0;
        String link = owed ? read.openCheckout(orderIds, clock.instant()).orElse(null) : null;
        return new OrderViewDto(p.number(), p.status(), p.currency(), p.total(), p.pendingTotal(), p.createdAt(), p.customerName(),
                maskEmail(p.customerEmail()), link, owed && !"CANCELLED".equals(p.status()),
                p.subOrders().stream().map(s -> new SubOrderViewDto(s.orderNumber(), s.external() ? s.sellerName() : storeName,
                        !s.external(), s.state(), s.total(), lines.getOrDefault(s.orderId(), List.of()),
                        delivery(deliveries.get(s.orderId())), timeline(timelines.get(s.orderId())))).toList());
    }

    /** Estados públicos del seguimiento; los internos (p. ej. PROCESSING) no se muestran al comprador. */
    static final java.util.Set<String> PUBLIC_STATES = java.util.Set.of("PAID", "READY", "SHIPPED", "DELIVERED", "CANCELLED");

    public static List<StepViewDto> timeline(List<StorefrontReadStore.StateRow> rows) {
        if (rows == null) {
            return List.of();
        }
        return rows.stream().filter(r -> PUBLIC_STATES.contains(r.state()))
                .sorted(java.util.Comparator.comparing(StorefrontReadStore.StateRow::at))
                .map(r -> new StepViewDto(r.state(), r.at())).toList();
    }

    private static DeliveryViewDto delivery(StorefrontReadStore.DeliveryRow row) {
        return row == null ? null : new DeliveryViewDto(row.pickup(), row.carrier(), row.trackingNumber(), row.pickupStore(),
                row.pickupAddress(), row.pickupHours());
    }

    private long purchaseOf(String token, long company, String clientKey) {
        if (!lookupLimiter.tryAcquire(clientKey, clock.instant())) {
            throw new ConflictException("Demasiadas consultas. Espera un momento.");
        }
        if (!StorefrontRules.wellFormed(token)) {
            throw new NotFoundException("Pedido no encontrado.");
        }
        return access.find(StorefrontRules.hash(token)).filter(a -> a.companyId() == company)
                .map(StorefrontAccessStore.Access::purchaseId)
                .orElseThrow(() -> new NotFoundException("Pedido no encontrado."));
    }

    private Long gateway(Long paymentMethodId) {
        if (paymentMethodId == null || payableGateways().stream().noneMatch(g -> g.id() == paymentMethodId)) {
            throw new OrderRuleViolation("Elige un medio de pago en línea disponible.");
        }
        return paymentMethodId;
    }

    private String returnUrl(String token) {
        return returnUrl == null ? null : returnUrl.replace("{token}", token);
    }

    /** Empresa de la tienda pública para los servicios que cuelgan de ella (404 si la tienda está apagada). */
    public long storeCompany() {
        return company();
    }

    /** Compra del enlace privado, con el mismo límite de consultas que ver el pedido. 404 si no es de la tienda. */
    public long purchaseFor(String token, String clientKey) {
        return purchaseOf(token, company(), clientKey);
    }

    private long company() {
        if (!enabled) {
            throw new NotFoundException("La tienda en línea no está habilitada.");
        }
        return companyId;
    }

    static RequestActor actor(long company) {
        return new RequestActor(company, ACTOR_ID, ACTOR_NAME, Set.of(PurchaseService.SALES_VIEW, PurchaseService.SALES_MANAGE));
    }

    static String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return null;
        }
        int at = email.indexOf('@');
        return email.charAt(0) + "••••" + email.substring(at);
    }
}
