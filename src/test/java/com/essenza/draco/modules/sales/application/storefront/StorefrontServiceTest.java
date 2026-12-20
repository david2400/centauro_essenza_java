package com.essenza.draco.modules.sales.application.storefront;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.essenza.draco.modules.sales.application.dto.payment.PurchaseCheckoutDto;
import com.essenza.draco.modules.sales.application.dto.payment.StartPurchaseCheckoutDto;
import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.CreatePurchaseRequest;
import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.PurchaseDetailDto;
import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.SubOrderDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.AddressInput;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.BuyerInput;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CheckoutRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CouponRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.LineInput;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ShippingRequest;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontAccessStore;
import com.essenza.draco.shared.common.logistics.ShippingQuotes;
import com.essenza.draco.shared.common.promotions.Coupons;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore;
import com.essenza.draco.modules.sales.application.input.purchase.CreatePurchaseUseCase;
import com.essenza.draco.modules.sales.application.input.purchase.GetPurchaseUseCase;
import com.essenza.draco.modules.sales.application.services.storefront.CheckoutStorefrontService;
import com.essenza.draco.modules.sales.application.services.storefront.GetBoughtTogetherService;
import com.essenza.draco.modules.sales.application.services.storefront.GetStoreBrandService;
import com.essenza.draco.modules.sales.application.services.storefront.GetStoreCardsService;
import com.essenza.draco.modules.sales.application.services.storefront.GetStoreFacetsService;
import com.essenza.draco.modules.sales.application.services.storefront.GetStoreInfoService;
import com.essenza.draco.modules.sales.application.services.storefront.GetStoreOrderService;
import com.essenza.draco.modules.sales.application.services.storefront.GetStoreProductService;
import com.essenza.draco.modules.sales.application.services.storefront.GetStoreSellerService;
import com.essenza.draco.modules.sales.application.services.storefront.ListReviewableProductsService;
import com.essenza.draco.modules.sales.application.services.storefront.ListStoreBrandsService;
import com.essenza.draco.modules.sales.application.services.storefront.ListStoreCategoriesService;
import com.essenza.draco.modules.sales.application.services.storefront.ListStoreReviewsService;
import com.essenza.draco.modules.sales.application.services.storefront.PayStoreOrderService;
import com.essenza.draco.modules.sales.application.services.storefront.QuoteStoreCartService;
import com.essenza.draco.modules.sales.application.services.storefront.QuoteStoreCouponService;
import com.essenza.draco.modules.sales.application.services.storefront.QuoteStoreShippingService;
import com.essenza.draco.modules.sales.application.services.storefront.SearchStoreProductsService;
import com.essenza.draco.modules.sales.application.services.storefront.SearchStoreWithFacetsService;
import com.essenza.draco.modules.sales.application.services.storefront.StorefrontSupport;
import com.essenza.draco.modules.sales.application.services.storefront.SubmitStoreReviewService;
import com.essenza.draco.modules.sales.application.services.storefront.SuggestStoreProductsService;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore.OfferRow;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore.PaymentOption;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore.ProductRow;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore.SkuRow;
import com.essenza.draco.modules.sales.application.services.payment.StartPurchaseCheckoutService;
import com.essenza.draco.modules.sales.domain.model.order.OrderRuleViolation;
import com.essenza.draco.modules.sales.domain.model.storefront.StorefrontRules;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.ActorScope;
import com.essenza.draco.shared.security.RequestActor;

/** Tienda pública con los puertos simulados: empresa fija, actor de servidor y enlace privado. */
class StorefrontServiceTest {

    static final long COMPANY = 7;
    StorefrontReadStore read;
    StorefrontAccessStore access;
    ShippingQuotes shippingQuotes;
    CreatePurchaseUseCase createPurchase;
    GetPurchaseUseCase getPurchase;
    StartPurchaseCheckoutService checkout;
    Store store;
    final List<RequestActor> actorsSeen = new ArrayList<>();

    @BeforeEach
    void setUp() {
        read = mock(StorefrontReadStore.class);
        access = mock(StorefrontAccessStore.class);
        shippingQuotes = mock(ShippingQuotes.class);
        createPurchase = mock(CreatePurchaseUseCase.class);
        getPurchase = mock(GetPurchaseUseCase.class);
        checkout = mock(StartPurchaseCheckoutService.class);
        store = service(true, "7", 3);
        when(read.gateways()).thenReturn(List.of(new PaymentOption(5, "Wompi", "WOMPI")));
    }

    /** Arma la tienda como en produccion: soporte compartido + un servicio por operacion. */
    Store service(boolean enabled, String company, int perHour) {
        StorefrontSupport support = new StorefrontSupport(read, access, shippingQuotes, createPurchase, getPurchase, checkout,
                Clock.fixed(Instant.parse("2026-11-09T15:00:00Z"), ZoneOffset.UTC), enabled, company, "Essenza", "COP",
                "https://tienda.example.co/es/pedido/{token}", new BigDecimal("8000"), perHour);
        return new Store(support);
    }

    static CheckoutRequest request(Long paymentMethod) {
        return new CheckoutRequest(new BuyerInput("Ana Pérez", "CC", "1020304050", "ana@x.co", "3001234567"),
                new AddressInput(null, null, "Calle 10 # 20-30", "Apto 301", "Medellín", "Antioquia", "Portería", 1L, 10L, 100L, null),
                List.of(new LineInput(11L, null, 2), new LineInput(12L, 90L, 1)), paymentMethod, true, null);
    }

    static PurchaseDetailDto purchase(BigDecimal pending) {
        return new PurchaseDetailDto(44L, "CMP-000044", "PENDING", false, "ONLINE", "COP", new BigDecimal("150000"), pending,
                "Ana Pérez", "CC", "1020304050", "ana@x.co", "3001234567", "storefront", "Tienda en línea",
                Instant.parse("2026-11-09T15:00:00Z"),
                List.of(new SubOrderDto(100L, "ORD-100", "PENDING", new BigDecimal("100000"), 1L, "Propia", false, 1, 2, null),
                        new SubOrderDto(101L, "ORD-101", "PENDING", new BigDecimal("50000"), 9L, "Moda Andina", true, 1, 1, null)));
    }

    @Test
    void catalogFiltersPassToTheStoreAndRejectBadPriceRanges() {
        when(read.search(anyLong(), any(), any(StorefrontReadStore.SearchFilter.class), any(), org.mockito.ArgumentMatchers.anyInt(),
                org.mockito.ArgumentMatchers.anyInt())).thenReturn(new StorefrontReadStore.ProductPage(List.of(), 0));
        store.search("camisa", 1L, 3L, new BigDecimal("50000"), new BigDecimal("150000"), "price_asc", 0, 12);
        ArgumentCaptor<StorefrontReadStore.SearchFilter> filter = ArgumentCaptor.forClass(StorefrontReadStore.SearchFilter.class);
        verify(read).search(eq(7L), eq("COP"), filter.capture(), eq("PRICE_ASC"), eq(0), eq(12));
        assertThat(filter.getValue().brandId()).isEqualTo(3L);
        assertThat(filter.getValue().minPrice()).isEqualByComparingTo("50000");
        assertThat(filter.getValue().maxPrice()).isEqualByComparingTo("150000");

        assertThatThrownBy(() -> store.search(null, null, null, new BigDecimal("200"), new BigDecimal("100"), null, 0, 12))
                .hasMessageContaining("mínimo");
        assertThatThrownBy(() -> store.search(null, null, null, new BigDecimal("-1"), null, null, 0, 12))
                .hasMessageContaining("negativo");
        assertThatThrownBy(() -> store.search(null, null, null, null, null, "CHEAPEST", 0, 12)).hasMessageContaining("Orden no válido");
    }

    @Test
    void marketplaceFiltersAreNormalizedAndValidated() {
        when(read.search(anyLong(), any(), any(StorefrontReadStore.SearchFilter.class), any(), org.mockito.ArgumentMatchers.anyInt(),
                org.mockito.ArgumentMatchers.anyInt())).thenReturn(new StorefrontReadStore.ProductPage(List.of(), 0));
        store.search(new com.essenza.draco.modules.sales.application.dto.storefront.CatalogQuery(null, null, null, null, null, null, true, " used ", 4), "discount", 0, 24);
        ArgumentCaptor<StorefrontReadStore.SearchFilter> filter = ArgumentCaptor.forClass(StorefrontReadStore.SearchFilter.class);
        verify(read).search(eq(7L), eq("COP"), filter.capture(), eq("DISCOUNT"), eq(0), eq(24));
        assertThat(filter.getValue().deals()).isTrue();
        assertThat(filter.getValue().condition()).isEqualTo("USED");
        assertThat(filter.getValue().minRating()).isEqualTo(4);

        assertThatThrownBy(() -> store.search(new com.essenza.draco.modules.sales.application.dto.storefront.CatalogQuery(null, null, null, null, null, null, false, "ROTO", null),
                null, 0, 24)).isInstanceOf(OrderRuleViolation.class).hasMessageContaining("Condición");
        assertThatThrownBy(() -> store.search(new com.essenza.draco.modules.sales.application.dto.storefront.CatalogQuery(null, null, null, null, null, null, false, null, 6),
                null, 0, 24)).isInstanceOf(OrderRuleViolation.class).hasMessageContaining("calificación");
        assertThatThrownBy(() -> store.facets(new com.essenza.draco.modules.sales.application.dto.storefront.CatalogQuery(null, null, null, new BigDecimal("9"), new BigDecimal("1"),
                null, false, null, null))).hasMessageContaining("mínimo");
    }

    @Test
    void facetsHideEmptyOptionsAndKeepOrder() {
        Map<String, Long> conditions = new java.util.LinkedHashMap<>();
        conditions.put("NEW", 4L);
        conditions.put("USED", 1L);
        conditions.put("REFURBISHED", 0L);
        when(read.facets(eq(7L), eq("COP"), any(StorefrontReadStore.SearchFilter.class))).thenReturn(new StorefrontReadStore.Facets(
                List.of(new StorefrontReadStore.FacetCount(2, "Hogar", 3)), List.of(new StorefrontReadStore.FacetCount(1, "Andes", 5)), 2,
                conditions, 0, 2));
        var facets = store.facets(new com.essenza.draco.modules.sales.application.dto.storefront.CatalogQuery("lino", null, null, null, null, null, false, null, null));
        assertThat(facets.categories()).extracting(o -> o.value() + ":" + o.label() + ":" + o.products()).containsExactly("2:Hogar:3");
        assertThat(facets.brands()).extracting(o -> o.value() + ":" + o.products()).containsExactly("1:5");
        assertThat(facets.deals()).isEqualTo(2);
        assertThat(facets.conditions()).extracting(o -> o.value() + ":" + o.label()).containsExactly("NEW:Nuevo", "USED:Usado");
        assertThat(facets.ratings()).extracting(o -> o.value() + ":" + o.products()).containsExactly("3:2");
        ArgumentCaptor<StorefrontReadStore.SearchFilter> filter = ArgumentCaptor.forClass(StorefrontReadStore.SearchFilter.class);
        verify(read).facets(eq(7L), eq("COP"), filter.capture());
        assertThat(filter.getValue().like()).isEqualTo(StorefrontRules.likePattern("lino"));
    }

    @Test
    void suggestMatchesCategoriesAndBrandsWithoutAccentsAndSkipsShortText() {
        when(read.search(anyLong(), any(), any(StorefrontReadStore.SearchFilter.class), any(), org.mockito.ArgumentMatchers.anyInt(),
                org.mockito.ArgumentMatchers.anyInt())).thenReturn(new StorefrontReadStore.ProductPage(List.of(), 0));
        when(read.categories(7L, "COP")).thenReturn(List.of(new StorefrontReadStore.CategoryRow(1, "Cafetería", "cafeteria", 2),
                new StorefrontReadStore.CategoryRow(2, "Café molido", "cafe", 9), new StorefrontReadStore.CategoryRow(3, "Hogar", "hogar", 5)));
        when(read.brands(7L, "COP")).thenReturn(List.of(new StorefrontReadStore.BrandRow(4, "Juan Valdez Café", 3, "jv")));

        var s = store.suggest(" CAFE ");
        assertThat(s.categories()).extracting(c -> c.name()).containsExactly("Café molido", "Cafetería");
        assertThat(s.brands()).extracting(b -> b.name()).containsExactly("Juan Valdez Café");
        verify(read).search(eq(7L), eq("COP"), any(StorefrontReadStore.SearchFilter.class), eq("RELEVANCE"), eq(0), eq(5));

        var empty = store.suggest("c");
        assertThat(empty.products()).isEmpty();
        assertThat(empty.categories()).isEmpty();
    }

    @Test
    void withTextAndNoSortOrdersByRelevanceAndPassesTheRawText() {
        when(read.search(anyLong(), any(), any(StorefrontReadStore.SearchFilter.class), any(), org.mockito.ArgumentMatchers.anyInt(),
                org.mockito.ArgumentMatchers.anyInt())).thenReturn(new StorefrontReadStore.ProductPage(List.of(), 0));
        store.search(new com.essenza.draco.modules.sales.application.dto.storefront.CatalogQuery("camisa lino", null, null, null, null, null, false, null, null), null, 0, 24);
        store.search(new com.essenza.draco.modules.sales.application.dto.storefront.CatalogQuery(null, null, null, null, null, null, false, null, null), " ", 0, 24);

        ArgumentCaptor<StorefrontReadStore.SearchFilter> filter = ArgumentCaptor.forClass(StorefrontReadStore.SearchFilter.class);
        ArgumentCaptor<String> sort = ArgumentCaptor.forClass(String.class);
        verify(read, org.mockito.Mockito.times(2)).search(eq(7L), eq("COP"), filter.capture(), sort.capture(),
                org.mockito.ArgumentMatchers.anyInt(), org.mockito.ArgumentMatchers.anyInt());
        assertThat(sort.getAllValues()).containsExactly("RELEVANCE", "NEWEST");
        assertThat(filter.getAllValues().get(0).text()).isEqualTo("camisa lino");
    }

    @Test
    void sellerPageOnlyForApprovedSellersAndWithoutPrivateData() {
        when(read.seller(7L, "COP", 9L)).thenReturn(java.util.Optional.of(new StorefrontReadStore.SellerRow(9L, "Moda Andina", "Medellín",
                "Ropa de lino", "http://inseguro.co", java.time.LocalDateTime.parse("2025-03-10T12:00:00"), 4)));
        var seller = store.seller(9L);
        assertThat(seller.name()).isEqualTo("Moda Andina");
        assertThat(seller.sinceYear()).isEqualTo(2025);
        assertThat(seller.website()).isNull(); // solo https
        assertThat(seller.products()).isEqualTo(4);
        assertThat(seller.reputation().level()).isNull(); // sin subpedidos en el último año: vendedor nuevo
        assertThat(seller.reputation().sales()).isZero();
        when(read.seller(7L, "COP", 10L)).thenReturn(java.util.Optional.empty());
        assertThatThrownBy(() -> store.seller(10L)).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> store.seller(0L)).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> store.seller(null)).isInstanceOf(NotFoundException.class);

        when(read.search(anyLong(), any(), any(StorefrontReadStore.SearchFilter.class), any(), org.mockito.ArgumentMatchers.anyInt(),
                org.mockito.ArgumentMatchers.anyInt())).thenReturn(new StorefrontReadStore.ProductPage(List.of(), 0));
        store.search(null, null, null, null, null, 9L, "NEWEST", 0, 24);
        ArgumentCaptor<StorefrontReadStore.SearchFilter> filter = ArgumentCaptor.forClass(StorefrontReadStore.SearchFilter.class);
        verify(read).search(eq(7L), eq("COP"), filter.capture(), eq("NEWEST"), eq(0), eq(24));
        assertThat(filter.getValue().sellerId()).isEqualTo(9L);
    }

    @Test
    void brandPageValidatesTheSlug() {
        when(read.brand(7L, "COP", "andes")).thenReturn(java.util.Optional.of(new StorefrontReadStore.BrandProfileRow(1L, "Andes", "andes",
                "  ", 2)));
        assertThat(store.brand("andes").description()).isNull();
        assertThatThrownBy(() -> store.brand("../etc")).isInstanceOf(NotFoundException.class);
        when(read.brand(7L, "COP", "nada")).thenReturn(java.util.Optional.empty());
        assertThatThrownBy(() -> store.brand("nada")).isInstanceOf(NotFoundException.class);
        verify(read, never()).brand(anyLong(), any(), eq("../etc"));
    }

    @Test
    void disabledOrWithoutCompanyAnswers404() {
        assertThatThrownBy(() -> service(false, "7", 3).categories()).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> service(true, " ", 3).info()).isInstanceOf(NotFoundException.class);
    }

    @Test
    void checkoutRunsAsTheStoreActorAndReturnsThePrivateLink() {
        when(createPurchase.create(any())).thenAnswer(inv -> {
            actorsSeen.add(ActorScope.current().orElseThrow());
            return purchase(new BigDecimal("158000"));
        });
        when(checkout.start(eq(44L), any())).thenAnswer(inv -> {
            actorsSeen.add(ActorScope.current().orElseThrow());
            return new PurchaseCheckoutDto("PUR-44-AB", new BigDecimal("158000"), "https://checkout.wompi.co/l/x", List.of());
        });
        var result = store.checkout(request(5L), "1.1.1.1");

        assertThat(result.purchaseNumber()).isEqualTo("CMP-000044");
        assertThat(result.checkoutUrl()).isEqualTo("https://checkout.wompi.co/l/x");
        assertThat(StorefrontRules.wellFormed(result.token())).isTrue();
        assertThat(actorsSeen).hasSize(2).allSatisfy(a -> {
            assertThat(a.companyId()).isEqualTo(COMPANY);
            assertThat(a.permissions()).containsExactlyInAnyOrder("VENTAS.VER", "VENTAS.GESTIONAR");
        });
        assertThat(ActorScope.current()).isEmpty(); // no queda fijado en el hilo
        verify(access).insert(eq(44L), eq(COMPANY), eq(StorefrontRules.hash(result.token())), eq("ana@x.co"), any());

        ArgumentCaptor<CreatePurchaseRequest> created = ArgumentCaptor.forClass(CreatePurchaseRequest.class);
        verify(createPurchase).create(created.capture());
        assertThat(created.getValue().details().channel()).isEqualTo("ONLINE");
        assertThat(created.getValue().details().delivery().shippingAmount()).isEqualByComparingTo("8000");
        assertThat(created.getValue().details().customer().customerId()).isNull();
        assertThat(created.getValue().lines()).extracting(CreatePurchaseRequest.Line::offerId).containsExactly(null, 90L);
        ArgumentCaptor<StartPurchaseCheckoutDto> started = ArgumentCaptor.forClass(StartPurchaseCheckoutDto.class);
        verify(checkout).start(eq(44L), started.capture());
        assertThat(started.getValue().returnUrl()).isEqualTo("https://tienda.example.co/es/pedido/" + result.token());
    }

    @Test
    void checkoutRejectsBadInputBeforeTouchingStock() {
        assertThatThrownBy(() -> store.checkout(request(99L), "2.2.2.2")).isInstanceOf(OrderRuleViolation.class)
                .hasMessageContaining("medio de pago");
        CheckoutRequest noTerms = new CheckoutRequest(request(5L).buyer(), request(5L).delivery(), request(5L).lines(), 5L, false, null);
        assertThatThrownBy(() -> store.checkout(noTerms, "3.3.3.3")).hasMessageContaining("términos");
        verify(createPurchase, never()).create(any());
    }

    @Test
    void checkoutIsRateLimitedPerClient() {
        for (int i = 0; i < 3; i++) {
            assertThatThrownBy(() -> store.checkout(request(99L), "9.9.9.9")).isInstanceOf(OrderRuleViolation.class);
        }
        assertThatThrownBy(() -> store.checkout(request(5L), "9.9.9.9")).isInstanceOf(ConflictException.class)
                .hasMessageContaining("Demasiados");
    }

    @Test
    void orderLookupNeedsAValidTokenOfTheStoreCompany() {
        String token = StorefrontRules.newToken();
        assertThatThrownBy(() -> store.order("nope", "4.4.4.4")).isInstanceOf(NotFoundException.class);
        when(access.find(StorefrontRules.hash(token))).thenReturn(Optional.of(new StorefrontAccessStore.Access(44, 8)));
        assertThatThrownBy(() -> store.order(token, "4.4.4.4")).isInstanceOf(NotFoundException.class); // otra empresa

        when(access.find(StorefrontRules.hash(token))).thenReturn(Optional.of(new StorefrontAccessStore.Access(44, COMPANY)));
        when(getPurchase.get(44L)).thenReturn(purchase(new BigDecimal("158000")));
        when(read.orderLines(any())).thenReturn(List.of(
                new StorefrontReadStore.LineRow(100, "Camisa", "CAM-M", 2, new BigDecimal("50000"), new BigDecimal("100000"))));
        when(read.openCheckout(any(), any())).thenReturn(Optional.of("https://checkout.wompi.co/l/x"));
        when(read.deliveries(any())).thenReturn(Map.of(100L,
                new StorefrontReadStore.DeliveryRow(100, false, "Envía", "GU-77", null, null, null)));
        var view = store.order(token, "4.4.4.4");
        assertThat(view.customerEmail()).isEqualTo("a••••@x.co");
        assertThat(view.canPay()).isTrue();
        assertThat(view.checkoutUrl()).isEqualTo("https://checkout.wompi.co/l/x");
        assertThat(view.subOrders()).extracting(s -> s.sellerName()).containsExactly("Essenza", "Moda Andina");
        assertThat(view.subOrders().get(0).lines()).hasSize(1);
        assertThat(view.subOrders().get(0).delivery().trackingNumber()).isEqualTo("GU-77");
        assertThat(view.subOrders().get(0).delivery().carrier()).isEqualTo("Envía");
        assertThat(view.subOrders().get(1).delivery()).isNull(); // sin datos de entrega: el subpedido sigue saliendo
    }

    @Test
    void catalogShowsTheStoreAndSellersCheapestFirstWithoutExactStock() {
        when(read.productBySlug("camisa-lino")).thenReturn(Optional.of(3L));
        when(read.products(List.of(3L))).thenReturn(Map.of(3L, new ProductRow(3, "camisa-lino", "Camisa de lino", "Fresca", null,
                "Ropa", "Andes")));
        when(read.skus(List.of(3L))).thenReturn(List.of(
                new SkuRow(11, 3, "CAM-M", "Talla M", null, true, new BigDecimal("120000"), new BigDecimal("150000"), 500),
                new SkuRow(12, 3, "CAM-L", "Talla L", null, false, new BigDecimal("120000"), null, 0)));
        when(read.offers(COMPANY, "COP", List.of(11L, 12L))).thenReturn(List.of(
                new OfferRow(90, 11, "Moda Andina", new BigDecimal("99000"), 4, 2, "NEW", 9L)));
        when(read.images(List.of(3L))).thenReturn(Map.of());
        when(read.reputations(eq(COMPANY), eq(java.util.Set.of(9L)), any())).thenReturn(Map.of(9L,
                new StorefrontReadStore.ReputationRow(9, 60, 1, 60, 58, 0)));
        var detail = store.product("camisa-lino");
        assertThat(detail.skus().get(0).options().get(0).reputation().level()).isEqualTo(5);
        assertThat(detail.skus().get(0).options().get(0).reputation().sales()).isEqualTo(50);
        assertThat(detail.skus().get(0).options().get(1).reputation()).isNull(); // la tienda no lleva termómetro
        ArgumentCaptor<java.time.LocalDateTime> since = ArgumentCaptor.forClass(java.time.LocalDateTime.class);
        verify(read).reputations(eq(COMPANY), any(), since.capture());
        assertThat(since.getValue()).isEqualTo(java.time.LocalDateTime.parse("2025-11-09T15:00:00"));
        assertThat(detail.skus()).hasSize(1); // la talla L no tiene stock propio ni ofertas
        assertThat(detail.skus().get(0).options()).extracting(o -> o.sellerName()).containsExactly("Moda Andina", "Essenza");
        assertThat(detail.skus().get(0).options().get(1).available()).isEqualTo(10);
        assertThatThrownBy(() -> store.product("x' OR 1=1")).isInstanceOf(NotFoundException.class);
        verify(read, never()).productBySlug("x' OR 1=1");
        verify(getPurchase, never()).get(anyLong());
    }

    @Test
    void cardsKeepTheRequestedOrderAndSkipWhatIsNoLongerForSale() {
        List<Long> ids = List.of(5L, 3L, 4L);
        when(read.products(ids)).thenReturn(Map.of(
                3L, new ProductRow(3, "camisa-lino", "Camisa de lino", null, null, "Ropa", null),
                5L, new ProductRow(5, "bolso", "Bolso", null, "https://cdn/b.jpg", null, null),
                4L, new ProductRow(4, "agotado", "Agotado", null, null, null, null)));
        when(read.skus(ids)).thenReturn(List.of(
                new SkuRow(11, 3, "CAM-M", "Talla M", null, true, new BigDecimal("120000"), null, 5),
                new SkuRow(21, 5, "BOL", "Único", null, true, new BigDecimal("80000"), null, 2)));
        when(read.offers(COMPANY, "COP", List.of(11L, 21L))).thenReturn(List.of());

        var cards = store.cards(List.of(5L, 3L, 5L, 4L, -1L));
        assertThat(cards).extracting(c -> c.slug()).containsExactly("bolso", "camisa-lino"); // 4 ya no se vende
        assertThat(cards.get(0).priceFrom()).isEqualByComparingTo("80000");
        assertThat(store.cards(List.of())).isEmpty();
        assertThat(store.cards(null)).isEmpty();
        List<Long> tooMany = java.util.stream.LongStream.rangeClosed(1, 61).boxed().toList();
        assertThatThrownBy(() -> store.cards(tooMany)).isInstanceOf(OrderRuleViolation.class);
    }

    @Test
    void cardsCarryHoverPhotoAndQuickAddOnlyForSingleVariantProducts() {
        List<Long> ids = List.of(5L, 3L);
        when(read.products(ids)).thenReturn(Map.of(
                3L, new ProductRow(3, "camisa-lino", "Camisa de lino", null, null, "Ropa", null),
                5L, new ProductRow(5, "bolso", "Bolso", null, "https://cdn/b.jpg", null, null)));
        when(read.skus(ids)).thenReturn(List.of(
                new SkuRow(11, 3, "CAM-M", "Talla M", null, true, new BigDecimal("120000"), null, 5),
                new SkuRow(12, 3, "CAM-L", "Talla L", null, false, new BigDecimal("125000"), null, 5),
                new SkuRow(21, 5, "BOL", "Único", null, true, new BigDecimal("80000"), null, 2)));
        when(read.offers(COMPANY, "COP", List.of(11L, 12L, 21L))).thenReturn(List.of(
                new OfferRow(90, 21, "Cueros del Sur", new BigDecimal("75000"), 30, 3, "NEW")));
        when(read.images(ids)).thenReturn(Map.of(5L, List.of("https://cdn/b.jpg", "https://cdn/b2.jpg")));

        var cards = store.cards(ids);
        var bolso = cards.get(0);
        assertThat(bolso.hoverImageUrl()).isEqualTo("https://cdn/b2.jpg"); // no repite la foto principal
        assertThat(bolso.quickAdd()).isNotNull();
        assertThat(bolso.quickAdd().skuId()).isEqualTo(21);
        assertThat(bolso.quickAdd().offerId()).isEqualTo(90L); // la opción más barata: el vendedor
        assertThat(bolso.quickAdd().price()).isEqualByComparingTo("75000");
        assertThat(bolso.available()).isEqualTo(10); // nunca el número exacto
        var camisa = cards.get(1);
        assertThat(camisa.quickAdd()).isNull(); // dos tallas: hay que elegir en la ficha
        assertThat(camisa.hoverImageUrl()).isNull();
    }

    static PurchaseDetailDto purchaseWithStatus(String status) {
        PurchaseDetailDto p = purchase(BigDecimal.ZERO);
        return new PurchaseDetailDto(p.id(), p.number(), status, false, p.channel(), p.currency(), p.total(), p.pendingTotal(),
                p.customerName(), p.customerDocType(), p.customerDocNumber(), p.customerEmail(), p.customerPhone(), p.createdBy(),
                p.createdByName(), p.createdAt(), p.subOrders());
    }

    @Test
    void reviewsShowOnlyPublicDataAndASummaryByStars() {
        var reviewStore = mock(com.essenza.draco.modules.sales.application.output.storefront.StorefrontReviewStore.class);
        store.setReviews(reviewStore);
        when(read.productBySlug("crema")).thenReturn(Optional.of(3L));
        when(reviewStore.distribution(3L)).thenReturn(Map.of(5, 3L, 4, 1L));
        when(reviewStore.approved(3L, 0, 10)).thenReturn(List.of(new com.essenza.draco.modules.sales.application.output.storefront
                .StorefrontReviewStore.ReviewRow(1, "Ana María Pérez Gómez", 5, " ", "Muy buena, la recomiendo", null, true)));
        var page = store.reviews("crema", 0, 10);
        assertThat(page.summary().count()).isEqualTo(4);
        assertThat(page.summary().average()).isEqualByComparingTo("4.8");
        assertThat(page.summary().byStars()).containsExactly(3L, 1L, 0L, 0L, 0L); // de 5 a 1 estrellas
        assertThat(page.items().get(0).author()).isEqualTo("Ana G.");
        assertThat(page.items().get(0).title()).isNull();
        assertThat(StorefrontRules.publicName(null)).isEqualTo("Cliente");
        assertThat(StorefrontRules.publicName("  luis ")).isEqualTo("luis");
    }

    @Test
    void onlyBuyersOfAPaidOrderCanReviewTheirProductsOnce() {
        var reviewStore = mock(com.essenza.draco.modules.sales.application.output.storefront.StorefrontReviewStore.class);
        store.setReviews(reviewStore);
        String token = StorefrontRules.newToken();
        when(access.find(StorefrontRules.hash(token))).thenReturn(Optional.of(new StorefrontAccessStore.Access(44, COMPANY)));
        var buyer = new com.essenza.draco.modules.sales.application.output.storefront.StorefrontReviewStore.Buyer(null, "Ana Pérez",
                "ana@x.co");
        when(reviewStore.buyer(44L)).thenReturn(Optional.of(buyer));
        when(reviewStore.purchasedProducts(44L)).thenReturn(Map.of(3L, "Crema"));
        var ok = new com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ReviewRequest(3L, 5, "Top",
                "Me encantó la textura");

        when(getPurchase.get(44L)).thenReturn(purchaseWithStatus("PENDING"));
        assertThatThrownBy(() -> store.review(token, ok, "7.7.7.1")).hasMessageContaining("recibas tu pedido");
        assertThat(store.reviewable(token, "7.7.7.1")).isEmpty();
        // Pagado o en camino todavía no: solo quien ya lo recibió.
        when(getPurchase.get(44L)).thenReturn(purchaseWithStatus("IN_DELIVERY"));
        assertThatThrownBy(() -> store.review(token, ok, "7.7.7.8")).hasMessageContaining("recibas tu pedido");
        assertThat(store.reviewable(token, "7.7.7.8")).isEmpty();

        when(getPurchase.get(44L)).thenReturn(purchaseWithStatus("DELIVERED"));
        assertThatThrownBy(() -> store.review(token, new com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos
                .ReviewRequest(9L, 5, null, "Me encantó la textura"), "7.7.7.2")).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> store.review(token, new com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos
                .ReviewRequest(3L, 6, null, "Me encantó la textura"), "7.7.7.3")).hasMessageContaining("1 a 5");
        assertThatThrownBy(() -> store.review(token, new com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos
                .ReviewRequest(3L, 4, null, "corto"), "7.7.7.4")).hasMessageContaining("10 caracteres");

        store.review(token, ok, "7.7.7.5");
        verify(reviewStore).insert(eq(3L), eq(buyer), eq(5), eq("Top"), eq("Me encantó la textura"), any());

        when(reviewStore.reviewedBy("ana@x.co", List.of(3L))).thenReturn(java.util.Set.of(3L));
        assertThatThrownBy(() -> store.review(token, ok, "7.7.7.6")).isInstanceOf(ConflictException.class);
        when(reviewStore.reviewStatuses(eq("ana@x.co"), any())).thenReturn(Map.of(3L, "APPROVED"));
        when(reviewStore.slugs(any())).thenReturn(Map.of(3L, "crema-karite"));
        assertThat(store.reviewable(token, "7.7.7.7")).singleElement().satisfies(r -> {
            assertThat(r.reviewed()).isTrue();
            assertThat(r.status()).isEqualTo("APPROVED");
            assertThat(r.slug()).isEqualTo("crema-karite");
        });
    }

    static ShippingQuotes.Option option(long card, long carrier, String name, String total, boolean free) {
        return new ShippingQuotes.Option(card, carrier, name, "LOCAL", null, BigDecimal.ONE, BigDecimal.ZERO, BigDecimal.ONE, false,
                new BigDecimal(total), BigDecimal.ZERO, free ? BigDecimal.ZERO : new BigDecimal(total), free, 1, 2, null,
                java.time.LocalDate.of(2026, 11, 11));
    }

    @Test
    void shippingUsesTheLogisticsTariffOrTheFixedAmountWithoutOne() {
        var lines = List.of(new LineInput(11L, null, 2));
        // Sin tarifario: valor fijo de la configuración.
        var fixed = store.shipping(new ShippingRequest(1L, 10L, 100L, "Medellín", "Antioquia", lines), "5.5.5.5");
        assertThat(fixed.options()).singleElement().satisfies(o -> assertThat(o.amount()).isEqualByComparingTo("8000"));
        verify(shippingQuotes, never()).quote(anyLong(), any());

        when(shippingQuotes.hasTariff(COMPANY)).thenReturn(true);
        when(read.ownPrices(List.of(11L))).thenReturn(Map.of(11L, new BigDecimal("100000")));
        when(shippingQuotes.quote(eq(COMPANY), any())).thenReturn(new ShippingQuotes.QuoteResult("LOCAL", null, 1L,
                List.of(option(3, 1, "Coordinadora", "6000", false), option(4, 2, "Servientrega", "9000", false))));
        var quoted = store.shipping(new ShippingRequest(1L, 10L, 100L, "Medellín", "Antioquia", lines), "5.5.5.5");
        assertThat(quoted.options()).extracting(o -> o.carrier()).containsExactly("Coordinadora", "Servientrega");
        ArgumentCaptor<ShippingQuotes.QuoteRequest> asked = ArgumentCaptor.forClass(ShippingQuotes.QuoteRequest.class);
        verify(shippingQuotes).quote(eq(COMPANY), asked.capture());
        assertThat(asked.getValue().cityId()).isEqualTo(100L);
        assertThat(asked.getValue().orderSubtotal()).isEqualByComparingTo("200000"); // precio vigente, no el del navegador
        assertThat(asked.getValue().items()).singleElement().satisfies(i -> assertThat(i.quantity()).isEqualTo(2));
        assertThat(asked.getValue().destinationLabel()).isEqualTo("Medellín, Antioquia");

        assertThatThrownBy(() -> store.shipping(new ShippingRequest(1L, 10L, null, "Medellín", "Antioquia", lines), "5.5.5.5"))
                .hasMessageContaining("ciudad");

        // Con tarifario y sin cobertura: no se puede comprar.
        when(shippingQuotes.quote(eq(COMPANY), any())).thenReturn(new ShippingQuotes.QuoteResult("NATIONAL", null, 1L, List.of()));
        assertThat(store.shipping(new ShippingRequest(1L, 20L, 200L, "Bogotá", "Cundinamarca", lines), "5.5.5.5").available()).isFalse();
        CheckoutRequest bogota = new CheckoutRequest(request(5L).buyer(),
                new AddressInput(null, null, "Calle 1 # 2-3", null, "Bogotá", "Cundinamarca", null, 1L, 20L, 200L, null),
                request(5L).lines(), 5L, true, null);
        assertThatThrownBy(() -> store.checkout(bogota, "7.7.7.7")).isInstanceOf(OrderRuleViolation.class)
                .hasMessageContaining("Bogotá");
        verify(createPurchase, never()).create(any());
    }

    @Test
    void checkoutRequotesAndKeepsTheChosenCarrier() {
        when(shippingQuotes.hasTariff(COMPANY)).thenReturn(true);
        when(shippingQuotes.quote(eq(COMPANY), any())).thenReturn(new ShippingQuotes.QuoteResult("LOCAL", null, 1L,
                List.of(option(3, 1, "Coordinadora", "6000", false), option(4, 2, "Servientrega", "9000", false))));
        when(createPurchase.create(any())).thenReturn(purchase(new BigDecimal("299000")));
        when(checkout.start(eq(44L), any())).thenReturn(new PurchaseCheckoutDto("R", BigDecimal.ONE, "https://x", List.of()));
        CheckoutRequest chosen = new CheckoutRequest(request(5L).buyer(), request(5L).delivery(), request(5L).lines(), 5L, true, 4L);
        store.checkout(chosen, "8.8.8.8");
        ArgumentCaptor<CreatePurchaseRequest> created = ArgumentCaptor.forClass(CreatePurchaseRequest.class);
        verify(createPurchase).create(created.capture());
        var delivery = created.getValue().details().delivery();
        assertThat(delivery.shippingAmount()).isEqualByComparingTo("9000");
        assertThat(delivery.carrierId()).isEqualTo(2L);
        assertThat(delivery.cityId()).isEqualTo(100L);
        assertThat(delivery.promisedDate()).isEqualTo(java.time.LocalDate.of(2026, 11, 11));

        CheckoutRequest gone = new CheckoutRequest(request(5L).buyer(), request(5L).delivery(), request(5L).lines(), 5L, true, 99L);
        assertThatThrownBy(() -> store.checkout(gone, "8.8.8.9")).isInstanceOf(ConflictException.class)
                .hasMessageContaining("ya no está disponible");
    }

    static Coupons.CouponTerms coupon(String kind, String value, java.time.LocalDateTime until, java.util.Set<Long> categories) {
        return new Coupons.CouponTerms(3L, "VERANO", kind, new BigDecimal(value), null, null, null, until, true, null, 0,
                java.util.Set.of(), java.util.Set.of(), categories, java.util.Set.of());
    }

    @Test
    void couponQuoteAppliesOnlyToWhatTheStoreSells() {
        Coupons coupons = mock(Coupons.class);
        store.setCoupons(coupons);
        when(coupons.findByCode("VERANO")).thenReturn(Optional.of(coupon("PERCENTAGE", "10", null, java.util.Set.of())));
        when(read.skuRefs(any())).thenReturn(Map.of(11L, new StorefrontReadStore.SkuRef(11, 10, 1L, new BigDecimal("50000"))));
        List<LineInput> cart = List.of(new LineInput(11L, null, 2), new LineInput(12L, 90L, 1));

        var quote = store.coupon(new CouponRequest(" VERANO ", cart), "1.1.1.1");
        assertThat(quote.valid()).isTrue();
        assertThat(quote.discount()).isEqualByComparingTo("10000"); // 10 % de 2 × 50.000; la oferta del vendedor no entra
        assertThat(quote.freeShipping()).isFalse();

        assertThat(store.coupon(new CouponRequest("NOEXISTE", cart), "1.1.1.1").valid()).isFalse();
        var onlySellers = store.coupon(new CouponRequest("VERANO", List.of(new LineInput(12L, 90L, 1))), "1.1.1.1");
        assertThat(onlySellers.valid()).isFalse();
        assertThat(onlySellers.message()).contains("vende la tienda");

        when(coupons.findByCode("VERANO")).thenReturn(Optional.of(
                coupon("PERCENTAGE", "10", java.time.LocalDateTime.of(2026, 11, 1, 0, 0), java.util.Set.of())));
        var expired = store.coupon(new CouponRequest("VERANO", cart), "1.1.1.1");
        assertThat(expired.valid()).isFalse();
        assertThat(expired.message()).contains("vencido");

        when(coupons.findByCode("VERANO")).thenReturn(Optional.of(coupon("FIXED_AMOUNT", "5000", null, java.util.Set.of(2L))));
        assertThat(store.coupon(new CouponRequest("VERANO", cart), "1.1.1.1").message()).contains("no aplica");
        assertThatThrownBy(() -> store.coupon(new CouponRequest(" ", cart), "1.1.1.1")).hasMessageContaining("código");
    }

    @Test
    void couponQuoteIsRateLimited() {
        store.setCoupons(mock(Coupons.class));
        List<LineInput> cart = List.of(new LineInput(11L, null, 1));
        for (int i = 0; i < 30; i++) {
            store.coupon(new CouponRequest("X" + i, cart), "7.7.7.7");
        }
        assertThatThrownBy(() -> store.coupon(new CouponRequest("X", cart), "7.7.7.7")).isInstanceOf(ConflictException.class);
    }

    @Test
    void checkoutSendsTheCouponWithTheOrder() {
        when(createPurchase.create(any())).thenReturn(purchase(new BigDecimal("150000")));
        when(checkout.start(eq(44L), any())).thenReturn(new PurchaseCheckoutDto("R", BigDecimal.ONE, "https://x", List.of()));
        CheckoutRequest withCoupon = new CheckoutRequest(request(5L).buyer(), request(5L).delivery(), request(5L).lines(), 5L, true,
                null, " VERANO ");
        store.checkout(withCoupon, "6.6.6.6");
        ArgumentCaptor<CreatePurchaseRequest> created = ArgumentCaptor.forClass(CreatePurchaseRequest.class);
        verify(createPurchase).create(created.capture());
        assertThat(created.getValue().details().discount().type()).isEqualTo("COUPON");
        assertThat(created.getValue().details().discount().couponCode()).isEqualTo("VERANO");
    }

    @Test
    void timelineShowsOnlyPublicStatesInOrderWithoutInternalDetails() {
        java.time.Instant t0 = java.time.Instant.parse("2026-11-01T15:00:00Z");
        var rows = java.util.List.of(
                new com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore.StateRow(7, "SHIPPED", t0.plusSeconds(7200)),
                new com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore.StateRow(7, "PROCESSING", t0.plusSeconds(60)),
                new com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore.StateRow(7, "PAID", t0));
        var steps = com.essenza.draco.modules.sales.application.services.storefront.StorefrontSupport.timeline(rows);
        assertThat(steps).extracting(s -> s.state()).containsExactly("PAID", "SHIPPED");
        assertThat(steps.get(1).at()).isEqualTo(t0.plusSeconds(7200));
        assertThat(com.essenza.draco.modules.sales.application.services.storefront.StorefrontSupport.timeline(null)).isEmpty();
    }

    @Test
    void attributeOptionsAreGroupedByAttributeAndUnknownOnesIgnored() {
        when(read.search(anyLong(), any(), any(StorefrontReadStore.SearchFilter.class), any(), org.mockito.ArgumentMatchers.anyInt(),
                org.mockito.ArgumentMatchers.anyInt())).thenReturn(new StorefrontReadStore.ProductPage(List.of(), 0));
        Map<Long, Long> attributeOf = new java.util.LinkedHashMap<>();
        attributeOf.put(4L, 1L);
        attributeOf.put(9L, 2L);
        attributeOf.put(5L, 1L);
        when(read.optionAttributes(any())).thenReturn(attributeOf);

        store.search(new com.essenza.draco.modules.sales.application.dto.storefront.CatalogQuery(null, 3L, null, null, null, null, false, null, null, null,
                List.of(4L, 9L, 5L, 4L, 77L)), null, 0, 24);

        ArgumentCaptor<StorefrontReadStore.SearchFilter> filter = ArgumentCaptor.forClass(StorefrontReadStore.SearchFilter.class);
        verify(read).search(eq(7L), eq("COP"), filter.capture(), any(), org.mockito.ArgumentMatchers.anyInt(),
                org.mockito.ArgumentMatchers.anyInt());
        assertThat(filter.getValue().attributes()).containsExactly(Map.entry(1L, List.of(4L, 5L)), Map.entry(2L, List.of(9L)));
        assertThat(filter.getValue().hasAttributes()).isTrue();
        assertThat(filter.getValue().withoutAttributes().hasAttributes()).isFalse();
    }

    @Test
    void withoutAttributeOptionsTheReadStoreIsNotAskedAndTooManyAreRejected() {
        when(read.search(anyLong(), any(), any(StorefrontReadStore.SearchFilter.class), any(), org.mockito.ArgumentMatchers.anyInt(),
                org.mockito.ArgumentMatchers.anyInt())).thenReturn(new StorefrontReadStore.ProductPage(List.of(), 0));
        store.search(new com.essenza.draco.modules.sales.application.dto.storefront.CatalogQuery(null, 3L, null, null, null, null, false, null, null), null, 0, 24);
        verify(read, never()).optionAttributes(any());

        List<Long> many = java.util.stream.LongStream.rangeClosed(1, 31).boxed().toList();
        assertThatThrownBy(() -> store.search(new com.essenza.draco.modules.sales.application.dto.storefront.CatalogQuery(null, 3L, null, null, null, null, false, null, null,
                null, many), null, 0, 24)).isInstanceOf(OrderRuleViolation.class).hasMessageContaining("opciones");
    }

    @Test
    void facetsCarryTheFilterableAttributesWithTheirOptions() {
        var color = new StorefrontReadStore.AttributeFacet(1, "Color", List.of(new StorefrontReadStore.FacetCount(4, "Rojo", 3),
                new StorefrontReadStore.FacetCount(5, "Azul", 1)));
        when(read.facets(eq(7L), eq("COP"), any(StorefrontReadStore.SearchFilter.class))).thenReturn(new StorefrontReadStore.Facets(
                List.of(), List.of(), 0, Map.of(), 0, 0, List.of(), List.of(color)));

        var facets = store.facets(new com.essenza.draco.modules.sales.application.dto.storefront.CatalogQuery(null, 3L, null, null, null, null, false, null, null));

        assertThat(facets.attributes()).singleElement().satisfies(a -> {
            assertThat(a.id()).isEqualTo(1);
            assertThat(a.name()).isEqualTo("Color");
            assertThat(a.options()).extracting(o -> o.value() + ":" + o.label() + ":" + o.products()).containsExactly("4:Rojo:3", "5:Azul:1");
        });
    }

    @Test
    void boughtTogetherAsksForTwoBasketsInTheLastYearAndCapsTheSize() {
        when(read.productBySlug("lino")).thenReturn(Optional.of(11L));
        when(read.boughtTogether(anyLong(), any(), anyLong(), any(), org.mockito.ArgumentMatchers.anyInt(),
                org.mockito.ArgumentMatchers.anyInt())).thenReturn(List.of());

        assertThat(store.boughtTogether("lino", 50)).isEmpty();

        verify(read).boughtTogether(7L, "COP", 11L, java.time.LocalDateTime.parse("2025-11-09T15:00:00"), 2, 8);
        verify(read, never()).products(any());
        assertThatThrownBy(() -> store.boughtTogether("../x", null)).isInstanceOf(NotFoundException.class);
    }

    static com.essenza.draco.shared.common.promotions.Promotions.PromotionRule promo(boolean combinable) {
        return new com.essenza.draco.shared.common.promotions.Promotions.PromotionRule(1L, "Navidad",
                com.essenza.draco.shared.common.promotions.Promotions.TIMED_PRICE, "PERCENT", new BigDecimal("20"), null, null, null,
                null, combinable, java.time.LocalDateTime.parse("2026-11-01T00:00:00"), java.time.LocalDateTime.parse("2026-11-20T00:00:00"),
                java.util.Set.of(10L), java.util.Set.of(), Map.of());
    }

    com.essenza.draco.shared.common.promotions.Promotions promotionsWith(boolean combinable) {
        var promotions = mock(com.essenza.draco.shared.common.promotions.Promotions.class);
        when(promotions.active(anyLong(), any())).thenReturn(List.of(promo(combinable)));
        store.setPromotions(promotions);
        when(read.skuRefs(any())).thenReturn(Map.of(11L, new StorefrontReadStore.SkuRef(11, 10, 1L, new BigDecimal("50000"))));
        return promotions;
    }

    @Test
    void cartQuoteAppliesPromotionsOnlyToWhatTheStoreSells() {
        promotionsWith(true);
        var quote = store.quote(new CouponRequest(null, List.of(new LineInput(11L, null, 2), new LineInput(12L, 90L, 1))), "2.2.2.2");
        assertThat(quote.promotionDiscount()).isEqualByComparingTo("20000"); // 20 % de 2 × 50.000; la oferta del vendedor no entra
        assertThat(quote.lines()).singleElement().satisfies(l -> {
            assertThat(l.skuId()).isEqualTo(11L);
            assertThat(l.discount()).isEqualByComparingTo("20000");
        });
        assertThat(quote.promotions()).extracting(p -> p.name()).containsExactly("Navidad");
        assertThat(quote.coupon()).isNull();
        assertThat(quote.totalDiscount()).isEqualByComparingTo("20000");
    }

    @Test
    void aCombinablePromotionAddsUpWithTheCouponAndOneThatIsNotKeepsTheBestForTheBuyer() {
        Coupons coupons = mock(Coupons.class);
        store.setCoupons(coupons);
        when(coupons.findByCode("VERANO")).thenReturn(Optional.of(coupon("PERCENTAGE", "10", null, java.util.Set.of())));
        List<LineInput> cart = List.of(new LineInput(11L, null, 2));

        promotionsWith(true);
        var both = store.quote(new CouponRequest("VERANO", cart), "3.3.3.3");
        assertThat(both.couponReplaced()).isFalse();
        assertThat(both.coupon().discount()).isEqualByComparingTo("8000"); // 10 % de 80.000 (ya con la promoción)
        assertThat(both.totalDiscount()).isEqualByComparingTo("28000");

        store = service(true, "7", 3);
        store.setCoupons(coupons);
        promotionsWith(false);
        var best = store.quote(new CouponRequest("VERANO", cart), "3.3.3.4");
        assertThat(best.couponReplaced()).isTrue(); // 20.000 de la promoción > 10.000 del cupón solo
        assertThat(best.coupon().message()).contains("promoción");
        assertThat(best.totalDiscount()).isEqualByComparingTo("20000");
    }

    @Test
    void checkoutSendsThePromotionDiscountOnTheStoreLineAndNotesIt() {
        promotionsWith(true);
        when(createPurchase.create(any())).thenReturn(purchase(new BigDecimal("130000")));
        when(checkout.start(eq(44L), any())).thenReturn(new PurchaseCheckoutDto("R", BigDecimal.ONE, "https://x", List.of()));
        store.checkout(request(5L), "4.4.4.4");
        ArgumentCaptor<CreatePurchaseRequest> created = ArgumentCaptor.forClass(CreatePurchaseRequest.class);
        verify(createPurchase).create(created.capture());
        assertThat(created.getValue().lines()).extracting(l -> l.skuId() + ":" + l.discount())
                .containsExactly("11:20000.00", "12:null");
        assertThat(created.getValue().details().internalNotes()).contains("Promociones: Navidad");
    }

    /** Superficie de la tienda sobre los servicios por operacion (antes la fachada StorefrontService). */
    static class Store {
        final StorefrontSupport support;
        final GetStoreInfoService infoService;
        final ListStoreCategoriesService categoriesService;
        final ListStoreBrandsService brandsService;
        final GetStoreBrandService brandService;
        final GetStoreSellerService sellerService;
        final SearchStoreProductsService searchProductsService;
        final SuggestStoreProductsService suggestService;
        final GetStoreFacetsService facetsService;
        final SearchStoreWithFacetsService searchFacetsService;
        final GetStoreCardsService cardsService;
        final GetBoughtTogetherService togetherService;
        final GetStoreProductService productService;
        final ListStoreReviewsService reviewsService;
        final ListReviewableProductsService reviewableService;
        final SubmitStoreReviewService submitReviewService;
        final QuoteStoreCouponService couponQuoteService;
        final QuoteStoreCartService cartQuoteService;
        final QuoteStoreShippingService shippingQuoteService;
        final CheckoutStorefrontService checkoutService;
        final GetStoreOrderService orderViewService;
        final PayStoreOrderService payOrderService;

        Store(StorefrontSupport support) {
            this.support = support;
            this.infoService = new GetStoreInfoService(support);
            this.categoriesService = new ListStoreCategoriesService(support);
            this.brandsService = new ListStoreBrandsService(support);
            this.brandService = new GetStoreBrandService(support);
            this.sellerService = new GetStoreSellerService(support);
            this.searchProductsService = new SearchStoreProductsService(support);
            this.suggestService = new SuggestStoreProductsService(searchProductsService, categoriesService, brandsService);
            this.facetsService = new GetStoreFacetsService(support);
            this.searchFacetsService = new SearchStoreWithFacetsService(searchProductsService, facetsService);
            this.cardsService = new GetStoreCardsService(support);
            this.togetherService = new GetBoughtTogetherService(support);
            this.productService = new GetStoreProductService(support);
            this.reviewsService = new ListStoreReviewsService(support);
            this.reviewableService = new ListReviewableProductsService(support);
            this.submitReviewService = new SubmitStoreReviewService(support);
            this.couponQuoteService = new QuoteStoreCouponService(support);
            this.cartQuoteService = new QuoteStoreCartService(support);
            this.shippingQuoteService = new QuoteStoreShippingService(support);
            this.checkoutService = new CheckoutStorefrontService(support);
            this.orderViewService = new GetStoreOrderService(support);
            this.payOrderService = new PayStoreOrderService(support);
        }

        void setReviews(com.essenza.draco.modules.sales.application.output.storefront.StorefrontReviewStore reviews) {
            support.setReviews(reviews);
        }

        void setCoupons(Coupons coupons) {
            support.setCoupons(coupons);
        }

        void setPromotions(com.essenza.draco.shared.common.promotions.Promotions promotions) {
            support.setPromotions(promotions);
        }

        com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.StoreInfoDto info() {
            return infoService.info();
        }

        java.util.List<com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CategoryDto> categories() {
            return categoriesService.categories();
        }

        java.util.List<com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.BrandDto> brands() {
            return brandsService.brands();
        }

        com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.BrandProfileDto brand(String slugOrId) {
            return brandService.brand(slugOrId);
        }

        com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.SellerProfileDto seller(Long sellerId) {
            return sellerService.seller(sellerId);
        }

        com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PageDto<com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ProductCardDto> search(
                String q, Long categoryId, Long brandId, java.math.BigDecimal minPrice, java.math.BigDecimal maxPrice,
                String sort, Integer page, Integer size) {
            return search(q, categoryId, brandId, minPrice, maxPrice, null, sort, page, size);
        }

        com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PageDto<com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ProductCardDto> search(
                String q, Long categoryId, Long brandId, java.math.BigDecimal minPrice, java.math.BigDecimal maxPrice,
                Long sellerId, String sort, Integer page, Integer size) {
            return search(new com.essenza.draco.modules.sales.application.dto.storefront.CatalogQuery(q, categoryId, brandId, minPrice, maxPrice,
                    sellerId, false, null, null), sort, page, size);
        }

        com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PageDto<com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ProductCardDto> search(
                com.essenza.draco.modules.sales.application.dto.storefront.CatalogQuery query, String sort, Integer page, Integer size) {
            return searchProductsService.search(query, sort, page, size);
        }

        com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.SuggestDto suggest(String q) {
            return suggestService.suggest(q);
        }

        com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CatalogSearchDto searchWithFacets(
                com.essenza.draco.modules.sales.application.dto.storefront.CatalogQuery query, String sort, Integer page, Integer size) {
            return searchFacetsService.searchWithFacets(query, sort, page, size);
        }

        com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.FacetsDto facets(
                com.essenza.draco.modules.sales.application.dto.storefront.CatalogQuery query) {
            return facetsService.facets(query);
        }

        java.util.List<com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ProductCardDto> cards(java.util.List<Long> ids) {
            return cardsService.cards(ids);
        }

        java.util.List<com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ProductCardDto> boughtTogether(String slugOrId, Integer size) {
            return togetherService.boughtTogether(slugOrId, size);
        }

        com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ProductDetailDto product(String slugOrId) {
            return productService.product(slugOrId);
        }

        com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ReviewPageDto reviews(String slugOrId, int page, int size) {
            return reviewsService.reviews(slugOrId, page, size);
        }

        java.util.List<com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ReviewableDto> reviewable(String token, String clientKey) {
            return reviewableService.reviewable(token, clientKey);
        }

        void review(String token, com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ReviewRequest request, String clientKey) {
            submitReviewService.review(token, request, clientKey);
        }

        com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CouponQuoteDto coupon(
                com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CouponRequest request, String clientKey) {
            return couponQuoteService.coupon(request, clientKey);
        }

        com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CartQuoteDto quote(
                com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CouponRequest request, String clientKey) {
            return cartQuoteService.quote(request, clientKey);
        }

        com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ShippingQuoteDto shipping(
                com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ShippingRequest request, String clientKey) {
            return shippingQuoteService.shipping(request, clientKey);
        }

        com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CheckoutResultDto checkout(
                com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CheckoutRequest request, String clientKey) {
            return checkoutService.checkout(request, clientKey);
        }

        com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.OrderViewDto order(String token, String clientKey) {
            return orderViewService.order(token, clientKey);
        }

        com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.OrderViewDto pay(String token, Long paymentMethodId, String clientKey) {
            return payOrderService.pay(token, paymentMethodId, clientKey);
        }
    }
}
