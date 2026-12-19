package com.essenza.draco.modules.sales.application.services.storefront;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.sales.application.dto.order.SaveOrderDetailsDto;
import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.CreatePurchaseRequest;
import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.PurchaseDetailDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.BrandDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.BrandProfileDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.BuyerInput;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CartQuoteDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CatalogSearchDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CategoryDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CheckoutRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CheckoutResultDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CouponQuoteDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CouponRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.FacetsDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.OrderViewDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PageDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ProductCardDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ProductDetailDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ReviewPageDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ReviewRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ReviewableDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.SellerProfileDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ShippingQuoteDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ShippingRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.StepViewDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.StoreInfoDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.SuggestDto;
import com.essenza.draco.modules.sales.application.input.storefront.CheckoutStorefrontUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.GetBoughtTogetherUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.GetStoreBrandUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.GetStoreCardsUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.GetStoreFacetsUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.GetStoreInfoUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.GetStoreOrderUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.GetStoreProductUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.GetStoreSellerUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.ListReviewableProductsUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.ListStoreBrandsUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.ListStoreCategoriesUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.ListStoreReviewsUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.PayStoreOrderUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.PlaceStoreOrderUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.QuoteStoreCartUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.QuoteStoreCouponUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.QuoteStoreShippingUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.SearchStoreProductsUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.SearchStoreWithFacetsUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.SubmitStoreReviewUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.SuggestStoreProductsUseCase;
import com.essenza.draco.modules.sales.application.output.gateway.PaymentGateways;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontAccessStore;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReviewStore;
import com.essenza.draco.modules.sales.application.services.payment.StartPurchaseCheckoutService;
import com.essenza.draco.modules.sales.application.services.purchase.PurchaseService;
import com.essenza.draco.modules.sales.domain.model.storefront.StorefrontRules.Buyer;
import com.essenza.draco.shared.common.bookings.ServiceProducts;
import com.essenza.draco.shared.common.logistics.ShippingQuotes;
import com.essenza.draco.shared.common.promotions.Coupons;
import com.essenza.draco.shared.common.promotions.Promotions;

/**
 * Fachada delegante de la tienda pública: la lógica vive en los servicios por operación de este paquete (las
 * anotaciones transaccionales aplican ahí) y el núcleo compartido en {@link StorefrontSupport}. Esta clase conserva
 * la superficie pública histórica (métodos, records y ayudas estáticas) para las pruebas que la arman a mano y los
 * consumidores internos; en producción Spring usa el constructor con los servicios por operación.
 */
@Service
public class StorefrontService {

    private final StorefrontSupport support;
    private final GetStoreInfoUseCase getInfo;
    private final ListStoreCategoriesUseCase listCategories;
    private final ListStoreBrandsUseCase listBrands;
    private final GetStoreBrandUseCase getBrand;
    private final GetStoreSellerUseCase getSeller;
    private final SearchStoreProductsUseCase searchProducts;
    private final SuggestStoreProductsUseCase suggestProducts;
    private final SearchStoreWithFacetsUseCase searchFacets;
    private final GetStoreFacetsUseCase getFacets;
    private final GetStoreCardsUseCase getCards;
    private final GetBoughtTogetherUseCase getTogether;
    private final GetStoreProductUseCase getProduct;
    private final ListStoreReviewsUseCase listReviews;
    private final ListReviewableProductsUseCase listReviewable;
    private final SubmitStoreReviewUseCase submitReview;
    private final QuoteStoreCouponUseCase quoteCoupon;
    private final QuoteStoreCartUseCase quoteCart;
    private final QuoteStoreShippingUseCase quoteShipping;
    private final CheckoutStorefrontUseCase checkoutStore;
    private final PlaceStoreOrderUseCase placeOrder;
    private final GetStoreOrderUseCase getOrder;
    private final PayStoreOrderUseCase payOrder;

    @Autowired
    public StorefrontService(StorefrontSupport support, GetStoreInfoUseCase getInfo, ListStoreCategoriesUseCase listCategories,
                             ListStoreBrandsUseCase listBrands, GetStoreBrandUseCase getBrand, GetStoreSellerUseCase getSeller,
                             SearchStoreProductsUseCase searchProducts, SuggestStoreProductsUseCase suggestProducts,
                             SearchStoreWithFacetsUseCase searchFacets, GetStoreFacetsUseCase getFacets, GetStoreCardsUseCase getCards,
                             GetBoughtTogetherUseCase getTogether, GetStoreProductUseCase getProduct, ListStoreReviewsUseCase listReviews,
                             ListReviewableProductsUseCase listReviewable, SubmitStoreReviewUseCase submitReview,
                             QuoteStoreCouponUseCase quoteCoupon, QuoteStoreCartUseCase quoteCart, QuoteStoreShippingUseCase quoteShipping,
                             CheckoutStorefrontUseCase checkoutStore, PlaceStoreOrderUseCase placeOrder, GetStoreOrderUseCase getOrder,
                             PayStoreOrderUseCase payOrder) {
        this.support = support;
        this.getInfo = getInfo;
        this.listCategories = listCategories;
        this.listBrands = listBrands;
        this.getBrand = getBrand;
        this.getSeller = getSeller;
        this.searchProducts = searchProducts;
        this.suggestProducts = suggestProducts;
        this.searchFacets = searchFacets;
        this.getFacets = getFacets;
        this.getCards = getCards;
        this.getTogether = getTogether;
        this.getProduct = getProduct;
        this.listReviews = listReviews;
        this.listReviewable = listReviewable;
        this.submitReview = submitReview;
        this.quoteCoupon = quoteCoupon;
        this.quoteCart = quoteCart;
        this.quoteShipping = quoteShipping;
        this.checkoutStore = checkoutStore;
        this.placeOrder = placeOrder;
        this.getOrder = getOrder;
        this.payOrder = payOrder;
    }

    /** Constructor crudo para las pruebas que arman el servicio a mano. */
    public StorefrontService(StorefrontReadStore read, StorefrontAccessStore access, ShippingQuotes shippingQuotes,
                             PurchaseService purchases, StartPurchaseCheckoutService checkout, boolean enabled, String companyId,
                             String storeName, String currency, String returnUrl, BigDecimal shipping, int checkoutsPerHour) {
        this(read, access, shippingQuotes, purchases, checkout, Clock.systemUTC(), enabled, companyId, storeName, currency, returnUrl,
                shipping, checkoutsPerHour);
    }

    /** Constructor crudo con reloj fijo. */
    public StorefrontService(StorefrontReadStore read, StorefrontAccessStore access, ShippingQuotes shippingQuotes,
                             PurchaseService purchases, StartPurchaseCheckoutService checkout, Clock clock, boolean enabled,
                             String companyId, String storeName, String currency, String returnUrl, BigDecimal shipping,
                             int checkoutsPerHour) {
        StorefrontSupport shared = new StorefrontSupport(read, access, shippingQuotes, purchases, checkout, clock, enabled, companyId,
                storeName, currency, returnUrl, shipping, checkoutsPerHour);
        this.support = shared;
        this.getInfo = new GetStoreInfoService(shared);
        this.listCategories = new ListStoreCategoriesService(shared);
        this.listBrands = new ListStoreBrandsService(shared);
        this.getBrand = new GetStoreBrandService(shared);
        this.getSeller = new GetStoreSellerService(shared);
        this.searchProducts = new SearchStoreProductsService(shared);
        this.suggestProducts = new SuggestStoreProductsService(this.searchProducts, this.listCategories, this.listBrands);
        this.getFacets = new GetStoreFacetsService(shared);
        this.searchFacets = new SearchStoreWithFacetsService(this.searchProducts, this.getFacets);
        this.getCards = new GetStoreCardsService(shared);
        this.getTogether = new GetBoughtTogetherService(shared);
        this.getProduct = new GetStoreProductService(shared);
        this.listReviews = new ListStoreReviewsService(shared);
        this.listReviewable = new ListReviewableProductsService(shared);
        this.submitReview = new SubmitStoreReviewService(shared);
        this.quoteCoupon = new QuoteStoreCouponService(shared);
        this.quoteCart = new QuoteStoreCartService(shared);
        this.quoteShipping = new QuoteStoreShippingService(shared);
        this.checkoutStore = new CheckoutStorefrontService(shared);
        this.placeOrder = new PlaceStoreOrderService(shared);
        this.getOrder = new GetStoreOrderService(shared);
        this.payOrder = new PayStoreOrderService(shared);
    }

    /** Servicios con agenda (opcional): se reservan desde su ficha, no desde el carrito. */
    public void setServices(ServiceProducts services) {
        support.setServices(services);
    }

    /** Pasarelas del servidor (opcional): la tienda solo ofrece los medios cuya pasarela tiene llaves. */
    public void setGateways(PaymentGateways gateways) {
        support.setGateways(gateways);
    }

    /** Reseñas (opcional: sin el adaptador la tienda funciona igual, sin calificaciones). */
    public void setReviews(StorefrontReviewStore reviews) {
        support.setReviews(reviews);
    }

    /** Cupones de Promociones (opcional: sin el módulo, la tienda no acepta cupones). */
    public void setCoupons(Coupons coupons) {
        support.setCoupons(coupons);
    }

    /** Promociones automáticas (opcional: sin el módulo, la tienda vende sin promociones). */
    public void setPromotions(Promotions promotions) {
        support.setPromotions(promotions);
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

    /** Compra abierta en la tienda: lo que recibe el comprador y la compra creada. */
    public record PlacedOrder(CheckoutResultDto result, PurchaseDetailDto purchase) {
    }

    // ── Catálogo ───────────────────────────────────────────────────────────

    public StoreInfoDto info() {
        return getInfo.info();
    }

    public List<CategoryDto> categories() {
        return listCategories.categories();
    }

    public List<BrandDto> brands() {
        return listBrands.brands();
    }

    public BrandProfileDto brand(String slugOrId) {
        return getBrand.brand(slugOrId);
    }

    public SellerProfileDto seller(Long sellerId) {
        return getSeller.seller(sellerId);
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

    /** Catálogo con todos los filtros (incluidos ofertas, condición y calificación). */
    public PageDto<ProductCardDto> search(CatalogQuery query, String sort, Integer page, Integer size) {
        return searchProducts.search(query, sort, page, size);
    }

    public SuggestDto suggest(String q) {
        return suggestProducts.suggest(q);
    }

    /** Listado y conteos de la misma búsqueda (la tienda los pide juntos: una llamada en vez de dos). */
    public CatalogSearchDto searchWithFacets(CatalogQuery query, String sort, Integer page, Integer size) {
        return searchFacets.searchWithFacets(query, sort, page, size);
    }

    /** Conteos de los filtros para la búsqueda actual (los mismos filtros que la búsqueda). */
    public FacetsDto facets(CatalogQuery query) {
        return getFacets.facets(query);
    }

    public List<ProductCardDto> cards(List<Long> ids) {
        return getCards.cards(ids);
    }

    public List<ProductCardDto> boughtTogether(String slugOrId, Integer size) {
        return getTogether.boughtTogether(slugOrId, size);
    }

    public ProductDetailDto product(String slugOrId) {
        return getProduct.product(slugOrId);
    }

    // ── Reseñas ────────────────────────────────────────────────────────────

    public ReviewPageDto reviews(String slugOrId, int page, int size) {
        return listReviews.reviews(slugOrId, page, size);
    }

    public List<ReviewableDto> reviewable(String token, String clientKey) {
        return listReviewable.reviewable(token, clientKey);
    }

    public void review(String token, ReviewRequest request, String clientKey) {
        submitReview.review(token, request, clientKey);
    }

    // ── Cotizaciones ───────────────────────────────────────────────────────

    public CouponQuoteDto coupon(CouponRequest request, String clientKey) {
        return quoteCoupon.coupon(request, clientKey);
    }

    public CartQuoteDto quote(CouponRequest request, String clientKey) {
        return quoteCart.quote(request, clientKey);
    }

    public ShippingQuoteDto shipping(ShippingRequest request, String clientKey) {
        return quoteShipping.shipping(request, clientKey);
    }

    // ── Compra ─────────────────────────────────────────────────────────────

    public CheckoutResultDto checkout(CheckoutRequest request, String clientKey) {
        return checkoutStore.checkout(request, clientKey);
    }

    public PlacedOrder place(BuyerInput buyerInput, Boolean acceptTerms, Long paymentMethodId, String clientKey,
                             java.util.function.Function<Buyer, CreatePurchaseRequest> order) {
        return placeOrder.place(buyerInput, acceptTerms, paymentMethodId, clientKey, order);
    }

    public OrderViewDto order(String token, String clientKey) {
        return getOrder.order(token, clientKey);
    }

    public OrderViewDto pay(String token, Long paymentMethodId, String clientKey) {
        return payOrder.pay(token, paymentMethodId, clientKey);
    }

    /** Empresa de la tienda pública para los servicios que cuelgan de ella (404 si la tienda está apagada). */
    public long storeCompany() {
        return support.company();
    }

    /** Compra del enlace privado, con el mismo límite de consultas que ver el pedido. 404 si no es de la tienda. */
    public long purchaseFor(String token, String clientKey) {
        return support.purchaseOf(token, support.company(), clientKey);
    }

    // ── Ayudas estáticas compartidas ───────────────────────────────────────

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
                customerNotes, StorefrontSupport.ACTOR_NAME);
    }

    public static List<StepViewDto> timeline(List<StorefrontReadStore.StateRow> rows) {
        return StorefrontSupport.timeline(rows);
    }
}
