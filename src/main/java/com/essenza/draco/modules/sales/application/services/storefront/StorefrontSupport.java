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
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.sales.application.dto.order.SaveOrderDetailsDto;
import com.essenza.draco.modules.sales.application.dto.payment.PurchaseCheckoutDto;
import com.essenza.draco.modules.sales.application.dto.payment.StartPurchaseCheckoutDto;
import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.CreatePurchaseRequest;
import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.PurchaseDetailDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.AppliedPromotionDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CouponQuoteDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.DeliveryViewDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.LineViewDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.OptionDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PackItemDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PromotionBadgeDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.SellerReputationDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ShippingOptionDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.StepViewDto;
import com.essenza.draco.modules.sales.application.output.gateway.PaymentGateway;
import com.essenza.draco.modules.sales.application.output.gateway.PaymentGateways;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontAccessStore;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore.OfferRow;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore.ProductRow;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore.SkuRef;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore.SkuRow;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReviewStore;
import com.essenza.draco.modules.sales.application.services.payment.StartPurchaseCheckoutService;
import com.essenza.draco.modules.sales.application.input.purchase.CreatePurchaseUseCase;
import com.essenza.draco.modules.sales.application.input.purchase.GetPurchaseUseCase;
import com.essenza.draco.modules.sales.application.services.purchase.PurchaseSupport;
import com.essenza.draco.modules.sales.application.dto.storefront.CatalogQuery;
import com.essenza.draco.modules.sales.application.dto.storefront.PlacedOrder;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CheckoutResultDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.OrderViewDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.SubOrderViewDto;
import com.essenza.draco.modules.sales.domain.model.order.CouponRule;
import com.essenza.draco.modules.sales.domain.model.order.DiscountType;
import com.essenza.draco.modules.sales.domain.model.order.OrderPricing;
import com.essenza.draco.modules.sales.domain.model.order.OrderRuleViolation;
import com.essenza.draco.modules.sales.domain.model.payment.GatewayProvider;
import com.essenza.draco.modules.sales.domain.model.storefront.RateLimiter;
import com.essenza.draco.modules.sales.domain.model.storefront.SellerReputation;
import com.essenza.draco.modules.sales.domain.model.storefront.StorefrontRules;
import com.essenza.draco.modules.sales.domain.model.storefront.StorefrontRules.Buyer;
import com.essenza.draco.modules.sales.domain.model.storefront.StorefrontRules.CartLine;
import com.essenza.draco.shared.common.bookings.ServiceProducts;
import com.essenza.draco.shared.common.logistics.ShippingQuotes;
import com.essenza.draco.shared.common.promotions.Coupons;
import com.essenza.draco.shared.common.promotions.Coupons.CouponTerms;
import com.essenza.draco.shared.common.promotions.PromotionPricing;
import com.essenza.draco.shared.common.promotions.Promotions;
import com.essenza.draco.shared.common.promotions.Promotions.PromotionRule;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.ActorScope;
import com.essenza.draco.shared.security.RequestActor;

/**
 * Núcleo compartido de la tienda pública: configuración del servidor, límites por cliente, promociones vigentes,
 * tarjetas y opciones de compra, cotización de envíos, promociones+cupón del carrito y apertura de la compra.
 * Los servicios por operación de este paquete llevan los casos de uso; aquí vive lo que ninguno debería repetir.
 */
@Service
public class StorefrontSupport {

    static final String ACTOR_ID = "storefront";
    static final String ACTOR_NAME = "Tienda en línea";
    static final int MAX_PAGE = 48;
    /** Vigencia de los cupones: la misma zona que las órdenes del panel. */
    static final ZoneId ZONE = ZoneId.of("America/Bogota");
    /** RELEVANCE: por coincidencia con el texto (con el índice del catálogo); es el orden por defecto cuando hay búsqueda. */
    static final Set<String> SORTS = Set.of("NEWEST", "NAME", "PRICE_ASC", "PRICE_DESC", "DISCOUNT", "RELEVANCE");

    final StorefrontReadStore read;
    final StorefrontAccessStore access;
    final ShippingQuotes shippingQuotes;
    final CreatePurchaseUseCase createPurchase;
    final GetPurchaseUseCase getPurchase;
    final StartPurchaseCheckoutService checkout;
    final Clock clock;
    final boolean enabled;
    final Long companyId;
    final String storeName;
    final String currency;
    final String returnUrl;
    final BigDecimal shipping;
    final RateLimiter checkoutLimiter;
    final RateLimiter lookupLimiter;
    final RateLimiter quoteLimiter;
    final RateLimiter couponLimiter;
    final RateLimiter reviewLimiter = new RateLimiter(10, Duration.ofHours(1), 10_000);
    StorefrontReviewStore reviews;
    Coupons coupons;
    PaymentGateways gateways;
    ServiceProducts services;
    Promotions promotions;

    @Autowired
    public StorefrontSupport(StorefrontReadStore read, StorefrontAccessStore access, ShippingQuotes shippingQuotes,
                             CreatePurchaseUseCase createPurchase, GetPurchaseUseCase getPurchase,
                             StartPurchaseCheckoutService checkout,
                             @Value("${essenza.storefront.enabled:false}") boolean enabled,
                             @Value("${essenza.storefront.company-id:}") String companyId,
                             @Value("${essenza.storefront.store-name:Tienda en línea}") String storeName,
                             @Value("${essenza.marketplace.catalog-currency:COP}") String currency,
                             @Value("${essenza.storefront.return-url:}") String returnUrl,
                             @Value("${essenza.storefront.shipping-amount:0}") BigDecimal shipping,
                             @Value("${essenza.storefront.checkouts-per-hour:10}") int checkoutsPerHour) {
        this(read, access, shippingQuotes, createPurchase, getPurchase, checkout, Clock.systemUTC(), enabled, companyId, storeName, currency, returnUrl,
                shipping, checkoutsPerHour);
    }

    public StorefrontSupport(StorefrontReadStore read, StorefrontAccessStore access, ShippingQuotes shippingQuotes,
                             CreatePurchaseUseCase createPurchase, GetPurchaseUseCase getPurchase,
                             StartPurchaseCheckoutService checkout, Clock clock, boolean enabled,
                             String companyId, String storeName, String currency, String returnUrl, BigDecimal shipping,
                             int checkoutsPerHour) {
        this.read = read;
        this.access = access;
        this.shippingQuotes = shippingQuotes;
        this.createPurchase = createPurchase;
        this.getPurchase = getPurchase;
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

    /** Servicios con agenda (opcional): se reservan desde su ficha, no desde el carrito. */
    @Autowired(required = false)
    public void setServices(ServiceProducts services) {
        this.services = services;
    }

    /** Pasarelas del servidor (opcional): la tienda solo ofrece los medios cuya pasarela tiene llaves. */
    @Autowired(required = false)
    public void setGateways(PaymentGateways gateways) {
        this.gateways = gateways;
    }

    /** Reseñas (opcional: sin el adaptador la tienda funciona igual, sin calificaciones). */
    @Autowired(required = false)
    public void setReviews(StorefrontReviewStore reviews) {
        this.reviews = reviews;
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

    List<StorefrontReadStore.PaymentOption> payableGateways() {
        List<StorefrontReadStore.PaymentOption> all = read.gateways();
        if (gateways == null) {
            return all;
        }
        return all.stream().filter(g -> GatewayProvider.tryParse(g.provider()).flatMap(gateways::find)
                .map(PaymentGateway::configured).orElse(false)).toList();
    }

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

    LocalDateTime nowLocal() {
        return LocalDateTime.now(clock.withZone(ZONE));
    }

    /** Categoría de cada producto, desde sus SKU (para las promociones por categoría). */
    Map<Long, Long> categoriesOf(Map<Long, List<SkuView>> skus) {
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
    List<PromotionBadgeDto> badges(long productId, Long categoryId, List<SkuView> views, List<PromotionRule> rules,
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

    /** Ventana de la reputación: subpedidos del último año. */
    static final Duration REPUTATION_WINDOW = Duration.ofDays(365);

    /** Reputación de cada vendedor (un vendedor sin subpedidos en la ventana queda como nuevo: nivel vacío y 0 ventas). */
    Map<Long, SellerReputationDto> reputations(long company, java.util.Collection<Long> sellerIds) {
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
    List<OptionDto> withReputation(List<OptionDto> options, Map<Long, SellerReputationDto> reputations) {
        return options.stream().map(o -> o.sellerId() == null ? o
                : new OptionDto(o.offerId(), o.sellerName(), o.store(), o.price(), o.available(), o.handlingDays(), o.condition(),
                        o.sellerId(), reputations.get(o.sellerId()))).toList();
    }

    static final Map<String, String> CONDITION_LABELS = Map.of("NEW", "Nuevo", "USED", "Usado", "REFURBISHED", "Reacondicionado");

    StorefrontReadStore.SearchFilter filter(CatalogQuery query) {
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

    /** Tope de marcas a la vez en un filtro (la URL de la tienda no debería traer más). */
    static final int MAX_BRANDS = 20;
    /** Tope de opciones de atributos a la vez en un filtro. */
    static final int MAX_OPTIONS = 30;

    /**
     * Opciones pedidas agrupadas por su atributo (en el orden en que llegan). Las que no existen o no son de un atributo
     * de tipo opción se ignoran: un enlace viejo no rompe la búsqueda.
     */
    Map<Long, List<Long>> attributeGroups(List<Long> optionIds) {
        List<Long> clean = optionIds == null ? List.of()
                : optionIds.stream().filter(id -> id != null && id > 0).distinct().toList();
        if (clean.size() > MAX_OPTIONS) {
            throw new OrderRuleViolation("Se pueden elegir hasta " + MAX_OPTIONS + " opciones a la vez.");
        }
        if (clean.isEmpty()) {
            return Map.of();
        }
        Map<Long, Long> attributeOf = read.optionAttributes(clean);
        Map<Long, List<Long>> groups = new LinkedHashMap<>();
        for (Long option : clean) {
            Long attribute = attributeOf.get(option);
            if (attribute != null) {
                groups.computeIfAbsent(attribute, k -> new ArrayList<>()).add(option);
            }
        }
        return groups;
    }

    /** Tope de {@link #cards(long, List)}: una página de favoritos o de vistos recientemente. */
    static final int MAX_CARDS = 60;

    /** Tope de "comprados juntos" por ficha. */
    static final int MAX_TOGETHER = 8;
    /** Ventana de pedidos que se miran para "comprados juntos". */
    static final Duration TOGETHER_WINDOW = Duration.ofDays(365);
    /** Compras distintas que necesita un producto para salir: con una sola se vería lo que llevó un cliente. */
    static final int MIN_TOGETHER_BASKETS = 2;

    List<com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ProductCardDto> cards(long company,
                                                                                                         List<Long> ids) {
        Map<Long, ProductRow> rows = read.products(ids);
        Map<Long, List<SkuView>> skus = skus(company, ids);
        Map<Long, List<String>> images = read.images(ids);
        List<PromotionRule> rules = activePromotions(company);
        Map<Long, Long> categoryOf = rules.isEmpty() ? Map.of() : categoriesOf(skus);
        LocalDateTime now = nowLocal();
        Map<Long, StorefrontReviewStore.Summary> ratings = reviews == null ? Map.of() : reviews.summaries(ids);
        List<com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ProductCardDto> cards = new ArrayList<>();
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
            int sellers = (int) views.stream().flatMap(v -> v.options().stream()).map(o -> o.store() ? "" : o.sellerName())
                    .distinct().count();
            String image = row.imageUrl() != null ? row.imageUrl()
                    : views.stream().map(SkuView::imageUrl).filter(u -> u != null).findFirst().orElse(null);
            String hover = images.getOrDefault(id, List.of()).stream().filter(u -> !u.equals(image)).findFirst().orElse(null);
            OptionDto cheapest = views.stream().flatMap(v -> v.options().stream()).min(Comparator.comparing(OptionDto::price))
                    .orElse(null);
            com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.QuickAddDto quick = null;
            if (views.size() == 1 && cheapest != null) {
                SkuView only = views.get(0);
                quick = new com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.QuickAddDto(only.skuId(),
                        cheapest.offerId(), cheapest.sellerName(), cheapest.price(), cheapest.available(), only.name());
            }
            PromotionBadgeDto promotion = rules.isEmpty() ? null
                    : badges(id, categoryOf.get(id), views, rules, now, false).stream().findFirst().orElse(null);
            cards.add(new com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ProductCardDto(row.id(), row.slug(),
                    row.name(), image, row.category(), row.brand(), from, compareAt, sellers, hover,
                    cheapest == null ? 0 : cheapest.available(), quick,
                    ratings.containsKey(id) ? ratings.get(id).average() : null, ratings.containsKey(id) ? ratings.get(id).count() : 0,
                    promotion));
        }
        return cards;
    }

    static final int REVIEW_PAGE = 10;
    /** Solo quien ya recibió el pedido puede calificar (compra verificada y producto en sus manos). */
    static final Set<String> REVIEWABLE = Set.of("DELIVERED");

    boolean paidPurchase(long company, long purchaseId) {
        return ActorScope.runAs(actor(company), () -> REVIEWABLE.contains(getPurchase.get(purchaseId).status()));
    }

    static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    record SkuView(long skuId, String code, String name, String imageUrl, BigDecimal compareAt, List<OptionDto> options) {
    }

    /** SKU con algo para vender: la tienda (si tiene stock en línea) y las ofertas, de menor a mayor precio. */
    Map<Long, List<SkuView>> skus(long company, List<Long> productIds) {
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
    CouponQuoteDto couponOn(String code, List<PromotionPricing.Item> items, PromotionPricing.Result promotions,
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
        CouponRule rule = couponRule(terms);
        try {
            OrderPricing.Result result = OrderPricing.price(priced, DiscountType.COUPON, null, rule, false, BigDecimal.ZERO, now);
            return new CouponQuoteDto(true, terms.code(), result.discountAmount(), rule.freeShipping(), null);
        } catch (OrderRuleViolation e) {
            return new CouponQuoteDto(false, terms.code(), BigDecimal.ZERO, false, e.getMessage());
        }
    }

    static CouponRule couponRule(CouponTerms terms) {
        return new CouponRule(terms.id(), terms.code(), terms.discountType(),
                terms.discountValue() == null ? BigDecimal.ZERO : terms.discountValue(), terms.maximumDiscount(), terms.minimumOrder(),
                terms.validFrom(), terms.validUntil(), terms.active(), terms.usageLimit(), terms.usageCount(), terms.products(),
                terms.excludedProducts(), terms.categories(), terms.excludedCategories());
    }

    /** El descuento, o null si es cero (la línea va sin descuento, como antes). */
    static BigDecimal positive(BigDecimal amount) {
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

    static String label(String city, String state) {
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

    /** Crea la compra, el enlace privado (solo su hash en la base) y el link de pago, a nombre de la tienda. */
    PlacedOrder open(long company, Buyer buyer, CreatePurchaseRequest create, Long method) {
        return ActorScope.runAs(actor(company), () -> {
            PurchaseDetailDto purchase = createPurchase.create(create);
            String token = StorefrontRules.newToken();
            access.insert(purchase.id(), company, StorefrontRules.hash(token), buyer.email(), clock.instant());
            PurchaseCheckoutDto link = checkout.start(purchase.id(), new StartPurchaseCheckoutDto(method, buyer.email(),
                    returnUrl(token)));
            return new PlacedOrder(new CheckoutResultDto(token, purchase.number(), link.amount(), link.checkoutUrl()), purchase);
        });
    }

    static Buyer buyer(com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.BuyerInput b) {
        return StorefrontRules.buyer(b == null ? null : new Buyer(b.name(), b.docType(), b.docNumber(), b.email(), b.phone()));
    }

    /** Los servicios se reservan con fecha y hora desde su ficha, no desde el carrito. */
    void rejectServices(List<CartLine> lines) {
        if (services != null
                && !services.serviceSkus(lines.stream().map(CartLine::skuId).filter(Objects::nonNull).toList()).isEmpty()) {
            throw new OrderRuleViolation("Los servicios se reservan desde su ficha, eligiendo fecha y hora.");
        }
    }

    /** Cupón del checkout: va con el subpedido de la tienda (Ventas lo valida y lo descuenta al crear la orden). */
    static SaveOrderDetailsDto.Discount couponOf(String code) {
        if (code == null || code.isBlank()) {
            return null;
        }
        String clean = code.strip();
        if (clean.length() > 50) {
            throw new OrderRuleViolation("El código del cupón no es válido.");
        }
        return new SaveOrderDetailsDto.Discount("COUPON", null, clean);
    }

    OrderViewDto view(PurchaseDetailDto p) {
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
    static final Set<String> PUBLIC_STATES = Set.of("PAID", "READY", "SHIPPED", "DELIVERED", "CANCELLED");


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

    public static List<StepViewDto> timeline(List<StorefrontReadStore.StateRow> rows) {
        if (rows == null) {
            return List.of();
        }
        return rows.stream().filter(r -> PUBLIC_STATES.contains(r.state()))
                .sorted(Comparator.comparing(StorefrontReadStore.StateRow::at))
                .map(r -> new StepViewDto(r.state(), r.at())).toList();
    }

    private static DeliveryViewDto delivery(StorefrontReadStore.DeliveryRow row) {
        return row == null ? null : new DeliveryViewDto(row.pickup(), row.carrier(), row.trackingNumber(), row.pickupStore(),
                row.pickupAddress(), row.pickupHours());
    }

    public long purchaseOf(String token, long company, String clientKey) {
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

    Long gateway(Long paymentMethodId) {
        if (paymentMethodId == null || payableGateways().stream().noneMatch(g -> g.id() == paymentMethodId)) {
            throw new OrderRuleViolation("Elige un medio de pago en línea disponible.");
        }
        return paymentMethodId;
    }

    String returnUrl(String token) {
        return returnUrl == null ? null : returnUrl.replace("{token}", token);
    }

    /** Empresa de la tienda, o 404 si la tienda está apagada. */
    public long company() {
        if (!enabled) {
            throw new NotFoundException("La tienda en línea no está habilitada.");
        }
        return companyId;
    }

    static RequestActor actor(long company) {
        return new RequestActor(company, ACTOR_ID, ACTOR_NAME, Set.of(PurchaseSupport.SALES_VIEW, PurchaseSupport.SALES_MANAGE));
    }

    static String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return null;
        }
        int at = email.indexOf('@');
        return email.charAt(0) + "••••" + email.substring(at);
    }

    /** Referencia para el lambda de promociones aplicadas en el carrito. */
    static AppliedPromotionDto appliedPromotion(PromotionPricing.Applied a) {
        return new AppliedPromotionDto(a.promotionId(), a.name(), a.type(), a.amount());
    }
}
