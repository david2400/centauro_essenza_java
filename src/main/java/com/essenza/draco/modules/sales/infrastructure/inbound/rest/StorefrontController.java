package com.essenza.draco.modules.sales.infrastructure.inbound.rest;

import com.essenza.draco.shared.common.web.ClientKeys;
import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ReviewPageDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ReviewRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ReviewableDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.BrandDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.BrandProfileDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.SellerProfileDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CategoryDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CheckoutRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CheckoutResultDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CartQuoteDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CouponQuoteDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CouponRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.OrderViewDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CatalogSearchDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.SuggestDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.FacetsDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PageDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PayRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ProductCardDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ProductDetailDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ShippingQuoteDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ShippingRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.StoreInfoDto;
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
import com.essenza.draco.modules.sales.application.input.storefront.QuoteStoreCartUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.QuoteStoreCouponUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.QuoteStoreShippingUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.SearchStoreProductsUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.SearchStoreWithFacetsUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.SubmitStoreReviewUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.SuggestStoreProductsUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

/**
 * API pública de la tienda en línea (sin sesión): agregar {@code /storefront/**} a las rutas públicas. Comprador
 * invitado; la empresa sale de la configuración, nunca de la petición. Apagada por defecto (404).
 */
@RestController
@RequestMapping("/storefront")
@Tag(name = "Storefront", description = "Tienda pública: catálogo multivendedor, compra de invitado y seguimiento del pedido")
public class StorefrontController {

    private final GetStoreInfoUseCase storeInfo;
    private final ListStoreCategoriesUseCase storeCategories;
    private final ListStoreBrandsUseCase storeBrands;
    private final GetStoreBrandUseCase storeBrand;
    private final GetStoreSellerUseCase storeSeller;
    private final SearchStoreProductsUseCase storeSearch;
    private final SuggestStoreProductsUseCase storeSuggest;
    private final SearchStoreWithFacetsUseCase storeSearchFacets;
    private final GetStoreFacetsUseCase storeFacets;
    private final GetStoreCardsUseCase storeCards;
    private final GetBoughtTogetherUseCase storeTogether;
    private final GetStoreProductUseCase storeProduct;
    private final QuoteStoreShippingUseCase storeShipping;
    private final QuoteStoreCouponUseCase storeCoupon;
    private final QuoteStoreCartUseCase storeQuote;
    private final CheckoutStorefrontUseCase storeCheckout;
    private final GetStoreOrderUseCase storeOrder;
    private final PayStoreOrderUseCase storePay;
    private final ListStoreReviewsUseCase storeReviews;
    private final ListReviewableProductsUseCase storeReviewable;
    private final SubmitStoreReviewUseCase storeSubmitReview;
    private final boolean trustForwarded;

    public StorefrontController(GetStoreInfoUseCase storeInfo, ListStoreCategoriesUseCase storeCategories,
                                ListStoreBrandsUseCase storeBrands, GetStoreBrandUseCase storeBrand, GetStoreSellerUseCase storeSeller,
                                SearchStoreProductsUseCase storeSearch, SuggestStoreProductsUseCase storeSuggest,
                                SearchStoreWithFacetsUseCase storeSearchFacets, GetStoreFacetsUseCase storeFacets,
                                GetStoreCardsUseCase storeCards, GetBoughtTogetherUseCase storeTogether,
                                GetStoreProductUseCase storeProduct, QuoteStoreShippingUseCase storeShipping,
                                QuoteStoreCouponUseCase storeCoupon, QuoteStoreCartUseCase storeQuote,
                                CheckoutStorefrontUseCase storeCheckout, GetStoreOrderUseCase storeOrder,
                                PayStoreOrderUseCase storePay, ListStoreReviewsUseCase storeReviews,
                                ListReviewableProductsUseCase storeReviewable, SubmitStoreReviewUseCase storeSubmitReview,
                                @Value("${essenza.storefront.trust-forwarded-for:false}") boolean trustForwarded) {
        this.storeInfo = storeInfo;
        this.storeCategories = storeCategories;
        this.storeBrands = storeBrands;
        this.storeBrand = storeBrand;
        this.storeSeller = storeSeller;
        this.storeSearch = storeSearch;
        this.storeSuggest = storeSuggest;
        this.storeSearchFacets = storeSearchFacets;
        this.storeFacets = storeFacets;
        this.storeCards = storeCards;
        this.storeTogether = storeTogether;
        this.storeProduct = storeProduct;
        this.storeShipping = storeShipping;
        this.storeCoupon = storeCoupon;
        this.storeQuote = storeQuote;
        this.storeCheckout = storeCheckout;
        this.storeOrder = storeOrder;
        this.storePay = storePay;
        this.storeReviews = storeReviews;
        this.storeReviewable = storeReviewable;
        this.storeSubmitReview = storeSubmitReview;
        this.trustForwarded = trustForwarded;
    }

    private com.essenza.draco.modules.sales.application.input.storefront.ListAnsweredQuestionsUseCase listAnsweredQuestions;
    private com.essenza.draco.modules.sales.application.input.storefront.AskStorefrontQuestionUseCase askQuestion;

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    public void setListAnsweredQuestions(com.essenza.draco.modules.sales.application.input.storefront.ListAnsweredQuestionsUseCase listAnsweredQuestions) {
        this.listAnsweredQuestions = listAnsweredQuestions;
    }

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    public void setAskQuestion(com.essenza.draco.modules.sales.application.input.storefront.AskStorefrontQuestionUseCase askQuestion) {
        this.askQuestion = askQuestion;
    }

    @Operation(summary = "Product questions", description = "Preguntas respondidas del producto (la respuesta más reciente primero).")
    @GetMapping("/products/{slug}/questions")
    public ResponseEntity<com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PageDto<
            com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.QuestionDto>> questions(
            @PathVariable String slug, @RequestParam(defaultValue = "0") int page) {
        return cached(requireAnswered().answered(slug, page));
    }

    @Operation(summary = "Ask", description = "Preguntar sobre el producto. Se publica cuando la tienda responde; sin datos de contacto.")
    @PostMapping("/products/{slug}/questions")
    public ResponseEntity<java.util.Map<String, String>> ask(@PathVariable String slug,
            @RequestBody com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.QuestionRequest request,
            HttpServletRequest http) {
        requireAsk().ask(slug, request == null ? null : request.question(), client(http));
        return ResponseEntity.status(HttpStatus.CREATED).cacheControl(CacheControl.noStore())
                .body(java.util.Map.of("status", "PENDING"));
    }

    private com.essenza.draco.modules.sales.application.input.storefront.ListAnsweredQuestionsUseCase requireAnswered() {
        if (listAnsweredQuestions == null) {
            throw new com.essenza.draco.shared.exceptions.NotFoundException("Las preguntas no están disponibles.");
        }
        return listAnsweredQuestions;
    }

    private com.essenza.draco.modules.sales.application.input.storefront.AskStorefrontQuestionUseCase requireAsk() {
        if (askQuestion == null) {
            throw new com.essenza.draco.shared.exceptions.NotFoundException("Las preguntas no están disponibles.");
        }
        return askQuestion;
    }

    @Operation(summary = "Store info", description = "Nombre, moneda, medios de pago en línea, tipos de documento y envío.")
    @GetMapping("/info")
    public ResponseEntity<StoreInfoDto> info() {
        return cached(storeInfo.info());
    }

    @Operation(summary = "Categories", description = "Categorías con productos a la venta.")
    @GetMapping("/categories")
    public ResponseEntity<List<CategoryDto>> categories() {
        return cached(storeCategories.categories());
    }

    @Operation(summary = "Brands", description = "Marcas con productos a la venta.")
    @GetMapping("/brands")
    public ResponseEntity<List<BrandDto>> brands() {
        return cached(storeBrands.brands());
    }

    @Operation(summary = "Brand", description = "Página pública de una marca (por slug o id) con productos a la venta.")
    @GetMapping("/brands/{slug}")
    public ResponseEntity<BrandProfileDto> brand(@PathVariable String slug) {
        return cached(storeBrand.brand(slug));
    }

    @Operation(summary = "Seller", description = "Página pública de un vendedor aprobado: nombre comercial, ciudad, descripción, "
            + "sitio web (https) y productos a la venta. Sin datos de contacto ni documento.")
    @GetMapping("/sellers/{id}")
    public ResponseEntity<SellerProfileDto> seller(@PathVariable Long id) {
        return cached(storeSeller.seller(id));
    }

    @Operation(summary = "Products", description = "Productos a la venta. q: texto; category y seller: id; brand: uno o varios ids (brand=1&brand=2 o brand=1,2; hasta 20); min_price y "
            + "max_price: sobre el precio desde; deals=true: solo con precio rebajado; condition: NEW, USED o REFURBISHED; "
            + "min_rating: 1 a 5; attr: ids de opciones de atributos de la ficha (attr=4&attr=9 o attr=4,9; hasta 30; alguna "
            + "de cada atributo); sort: NEWEST, NAME, PRICE_ASC, PRICE_DESC, DISCOUNT (mayor descuento) o RELEVANCE (por "
            + "coincidencia con q; es el orden por defecto cuando hay q).")
    @GetMapping("/products")
    public ResponseEntity<PageDto<ProductCardDto>> products(@RequestParam(value = "q", required = false) String q,
                                                            @RequestParam(value = "category", required = false) Long category,
                                                            @RequestParam(value = "brand", required = false) List<Long> brand,
                                                            @RequestParam(value = "seller", required = false) Long seller,
                                                            @RequestParam(value = "min_price", required = false) BigDecimal minPrice,
                                                            @RequestParam(value = "max_price", required = false) BigDecimal maxPrice,
                                                            @RequestParam(value = "deals", required = false) Boolean deals,
                                                            @RequestParam(value = "condition", required = false) String condition,
                                                            @RequestParam(value = "min_rating", required = false) Integer minRating,
                                                            @RequestParam(value = "attr", required = false) List<Long> attr,
                                                            @RequestParam(value = "sort", required = false) String sort,
                                                            @RequestParam(value = "page", required = false) Integer page,
                                                            @RequestParam(value = "size", required = false) Integer size) {
        return cached(storeSearch.search(new com.essenza.draco.modules.sales.application.dto.storefront.CatalogQuery(q, category, null, minPrice, maxPrice, seller,
                Boolean.TRUE.equals(deals), condition, minRating, brand, attr), sort, page, size));
    }

    @Operation(summary = "Search suggestions", description = "Sugerencias mientras se escribe: hasta 5 productos por relevancia "
            + "y 3 categorías y 3 marcas cuyo nombre contiene q (sin tildes). Con menos de 2 letras, todo vacío.")
    @GetMapping("/suggest")
    public ResponseEntity<SuggestDto> suggest(@RequestParam(value = "q", required = false) String q) {
        return cached(storeSuggest.suggest(q));
    }

    @Operation(summary = "Product search", description = "Listado y conteos de filtros de la misma búsqueda en una respuesta "
            + "({products, facets}); mismos parámetros que /products. La tienda lo usa en vez de /products + /products/facets. "
            + "Con category, facets.attributes trae los atributos filtrables de la ficha con sus opciones.")
    @GetMapping("/products/search")
    public ResponseEntity<CatalogSearchDto> productSearch(@RequestParam(value = "q", required = false) String q,
                                                          @RequestParam(value = "category", required = false) Long category,
                                                          @RequestParam(value = "brand", required = false) List<Long> brand,
                                                          @RequestParam(value = "seller", required = false) Long seller,
                                                          @RequestParam(value = "min_price", required = false) BigDecimal minPrice,
                                                          @RequestParam(value = "max_price", required = false) BigDecimal maxPrice,
                                                          @RequestParam(value = "deals", required = false) Boolean deals,
                                                          @RequestParam(value = "condition", required = false) String condition,
                                                          @RequestParam(value = "min_rating", required = false) Integer minRating,
                                                          @RequestParam(value = "attr", required = false) List<Long> attr,
                                                          @RequestParam(value = "sort", required = false) String sort,
                                                          @RequestParam(value = "page", required = false) Integer page,
                                                          @RequestParam(value = "size", required = false) Integer size) {
        return cached(storeSearchFacets.searchWithFacets(new com.essenza.draco.modules.sales.application.dto.storefront.CatalogQuery(q, category, null, minPrice, maxPrice, seller,
                Boolean.TRUE.equals(deals), condition, minRating, brand, attr), sort, page, size));
    }

    @Operation(summary = "Product facets", description = "Cuántos productos hay por categoría, marca, oferta, condición y "
            + "calificación para la búsqueda actual (mismos parámetros que /products). Cada grupo se cuenta sin su propio filtro.")
    @GetMapping("/products/facets")
    public ResponseEntity<FacetsDto> facets(@RequestParam(value = "q", required = false) String q,
                                            @RequestParam(value = "category", required = false) Long category,
                                            @RequestParam(value = "brand", required = false) List<Long> brand,
                                            @RequestParam(value = "seller", required = false) Long seller,
                                            @RequestParam(value = "min_price", required = false) BigDecimal minPrice,
                                            @RequestParam(value = "max_price", required = false) BigDecimal maxPrice,
                                            @RequestParam(value = "deals", required = false) Boolean deals,
                                            @RequestParam(value = "condition", required = false) String condition,
                                            @RequestParam(value = "min_rating", required = false) Integer minRating,
                                            @RequestParam(value = "attr", required = false) List<Long> attr) {
        return cached(storeFacets.facets(new com.essenza.draco.modules.sales.application.dto.storefront.CatalogQuery(q, category, null, minPrice, maxPrice, seller,
                Boolean.TRUE.equals(deals), condition, minRating, brand, attr)));
    }

    @Operation(summary = "Product cards", description = "Tarjetas de los productos indicados (ids separados por coma, máximo 60), en "
            + "el mismo orden; se omiten los que ya no se venden. Para favoritos y vistos recientemente.")
    @GetMapping("/products/cards")
    public ResponseEntity<List<ProductCardDto>> cards(@RequestParam(value = "ids", required = false) List<Long> ids) {
        return cached(storeCards.cards(ids));
    }

    @Operation(summary = "Bought together", description = "Productos que más se compraron junto con este en pedidos pagados del "
            + "último año (size: 1 a 8, por defecto 4). Cada uno debe aparecer en al menos dos compras distintas; lista vacía si "
            + "todavía no hay datos.")
    @GetMapping("/products/{slug}/bought-together")
    public ResponseEntity<List<ProductCardDto>> boughtTogether(@PathVariable String slug,
                                                               @RequestParam(value = "size", required = false) Integer size) {
        return cached(storeTogether.boughtTogether(slug, size));
    }

    @Operation(summary = "Product", description = "Ficha por slug (o id): SKU y quién los vende (tienda y vendedores).")
    @GetMapping("/products/{slug}")
    public ResponseEntity<ProductDetailDto> product(@PathVariable String slug) {
        return cached(storeProduct.product(slug));
    }

    @Operation(summary = "Shipping quote", description = "Opciones de envío para el destino (ids del catálogo de parametros) y el "
            + "carrito, con el tarifario de logística (available=false: no se envía a ese lugar).")
    @PostMapping("/shipping")
    public ResponseEntity<ShippingQuoteDto> shipping(@RequestBody ShippingRequest request, HttpServletRequest http) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(storeShipping.shipping(request, client(http)));
    }

    @Operation(summary = "Coupon", description = "Vista previa de un cupón de la tienda para el carrito (no lo reserva).")
    @PostMapping("/coupon")
    public ResponseEntity<CouponQuoteDto> coupon(@RequestBody CouponRequest request, HttpServletRequest http) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(storeCoupon.coupon(request, client(http)));
    }

    @Operation(summary = "Cart quote", description = "Descuentos del carrito antes de pagar: promociones automáticas de la tienda "
            + "por línea propia y, si viene code, el cupón. Si una promoción no se suma con cupones, se queda lo que más le "
            + "conviene al comprador (coupon_replaced). El checkout lo vuelve a calcular.")
    @PostMapping("/cart/quote")
    public ResponseEntity<CartQuoteDto> cartQuote(@RequestBody CouponRequest request, HttpServletRequest http) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(storeQuote.quote(request, client(http)));
    }

    @Operation(summary = "Checkout", description = "Compra de invitado: crea la compra y el link de pago. Responde el secreto del "
            + "enlace de seguimiento (solo esta vez).")
    @PostMapping("/checkout")
    public ResponseEntity<CheckoutResultDto> checkout(@RequestBody CheckoutRequest request, HttpServletRequest http) {
        return ResponseEntity.status(HttpStatus.CREATED).cacheControl(CacheControl.noStore())
                .body(storeCheckout.checkout(request, client(http)));
    }

    @Operation(summary = "Order", description = "Estado del pedido por su enlace privado.")
    @GetMapping("/orders/{token}")
    public ResponseEntity<OrderViewDto> order(@PathVariable String token, HttpServletRequest http) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(storeOrder.order(token, client(http)));
    }

    @Operation(summary = "Pay", description = "Nuevo link de pago por el saldo del pedido.")
    @PostMapping("/orders/{token}/pay")
    public ResponseEntity<OrderViewDto> pay(@PathVariable String token, @RequestBody PayRequest request, HttpServletRequest http) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(storePay.pay(token, request == null ? null : request.paymentMethodId(), client(http)));
    }

    @Operation(summary = "Product reviews", description = "Reseñas aprobadas del producto (más recientes primero) y su resumen.")
    @GetMapping("/products/{slug}/reviews")
    public ResponseEntity<ReviewPageDto> reviews(@PathVariable String slug, @RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "10") int size) {
        return cached(storeReviews.reviews(slug, page, size));
    }

    @Operation(summary = "Reviewable products", description = "Productos del pedido que el comprador puede calificar.")
    @GetMapping("/orders/{token}/reviews")
    public ResponseEntity<List<ReviewableDto>> reviewable(@PathVariable String token, HttpServletRequest http) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(storeReviewable.reviewable(token, client(http)));
    }

    @Operation(summary = "Review", description = "Calificar un producto del pedido. Queda pendiente hasta que el panel la apruebe.")
    @PostMapping("/orders/{token}/reviews")
    public ResponseEntity<java.util.Map<String, String>> review(@PathVariable String token, @RequestBody ReviewRequest request,
                                                                HttpServletRequest http) {
        storeSubmitReview.review(token, request, client(http));
        return ResponseEntity.status(HttpStatus.CREATED).cacheControl(CacheControl.noStore())
                .body(java.util.Map.of("status", "PENDING"));
    }

    /** IP del comprador para el límite de intentos (X-Forwarded-For solo detrás de un proxy de confianza). */
    String client(HttpServletRequest http) {
        return ClientKeys.of(http, trustForwarded);
    }

    private static <T> ResponseEntity<T> cached(T body) {
        return ResponseEntity.ok().cacheControl(CacheControl.maxAge(30, java.util.concurrent.TimeUnit.SECONDS).cachePublic()).body(body);
    }
}
