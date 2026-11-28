package com.essenza.draco.modules.sales;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore;
import com.essenza.draco.modules.sales.domain.model.storefront.StorefrontRules;
import com.essenza.draco.modules.sales.infrastructure.outbound.repositories.storefront.StorefrontJdbcAdapter;

/**
 * Lecturas de la tienda pública contra MySQL/MariaDB. Crea sus propias tablas mínimas: SOLO en una base dedicada
 * cuyo nombre termine en {@code _test} (variable STOREFRONT_IT_DB_URL; usuario y clave como MARKETPLACE_IT_DB_*).
 */
@EnabledIfEnvironmentVariable(named = "STOREFRONT_IT_DB_URL", matches = "jdbc:.*_test(\\?.*)?")
class StorefrontReadIT {

    static final long COMPANY = 5;
    static NamedParameterJdbcTemplate jdbc;
    static StorefrontJdbcAdapter store;

    static void sql(String statement) {
        jdbc.getJdbcOperations().execute(statement);
    }

    @BeforeAll
    static void setUp() {
        String url = System.getenv("STOREFRONT_IT_DB_URL");
        assertThat(url).matches("jdbc:.*_test(\\?.*)?");
        jdbc = new NamedParameterJdbcTemplate(new DriverManagerDataSource(url, System.getenv("MARKETPLACE_IT_DB_USER"),
                System.getenv().getOrDefault("MARKETPLACE_IT_DB_PASSWORD", "")));
        for (String t : List.of("product_questions", "mp_disputes", "order_events", "orders", "product_reviews", "storefront_shipping_rates", "storefront_access", "payments", "product_orders", "payment_types", "mp_offers", "mp_sellers",
                "stock_items", "warehouses", "product_images", "product_skus", "products", "categories", "brands")) {
            sql("DROP TABLE IF EXISTS " + t);
        }
        sql("CREATE TABLE categories (id_category BIGINT PRIMARY KEY, name VARCHAR(80), slug VARCHAR(80), deleted TINYINT(1) DEFAULT 0)");
        sql("CREATE TABLE brands (id_brand BIGINT PRIMARY KEY, name VARCHAR(80), description VARCHAR(500), slug VARCHAR(160), deleted TINYINT(1) DEFAULT 0)");
        sql("""
                CREATE TABLE products (id_product BIGINT PRIMARY KEY, name VARCHAR(150), description VARCHAR(500), slug VARCHAR(160),
                  status VARCHAR(20), image_url VARCHAR(255), category_id BIGINT, brand_id BIGINT, deleted TINYINT(1) DEFAULT 0)""");
        sql("""
                CREATE TABLE product_skus (id_sku BIGINT PRIMARY KEY, product_id BIGINT, code VARCHAR(64), name VARCHAR(150),
                  image_url VARCHAR(255), is_default TINYINT(1), price DECIMAL(15,2), compare_at_price DECIMAL(15,2),
                  active TINYINT(1), deleted TINYINT(1) DEFAULT 0)""");
        sql("CREATE TABLE product_images (id_image BIGINT PRIMARY KEY, product_id BIGINT, url VARCHAR(255), position INT, deleted TINYINT(1) DEFAULT 0)");
        sql("""
                CREATE TABLE warehouses (id_warehouse BIGINT PRIMARY KEY, active TINYINT(1), allow_online TINYINT(1),
                  warehouse_type VARCHAR(15), deleted TINYINT(1) DEFAULT 0)""");
        sql("""
                CREATE TABLE stock_items (id_stock_item BIGINT AUTO_INCREMENT PRIMARY KEY, sku_id BIGINT, warehouse_id BIGINT,
                  on_hand INT, reserved INT, deleted TINYINT(1) DEFAULT 0)""");
        sql("""
                CREATE TABLE mp_sellers (id BIGINT PRIMARY KEY, company_id BIGINT, kind VARCHAR(10), legal_name VARCHAR(200),
                  trade_name VARCHAR(200), status VARCHAR(20), city VARCHAR(120), description TEXT, website VARCHAR(200),
                  approved_at DATETIME(6), doc_number VARCHAR(30), email VARCHAR(160))""");
        sql("""
                CREATE TABLE orders (id_order BIGINT PRIMARY KEY, seller_id BIGINT, state VARCHAR(20), shipped_at DATETIME(6),
                  ship_by DATE, created_at DATETIME(6), deleted TINYINT(1) DEFAULT 0)""");
        sql("""
                CREATE TABLE product_questions (id BIGINT AUTO_INCREMENT PRIMARY KEY, company_id BIGINT NOT NULL, product_id BIGINT NOT NULL,
                  question VARCHAR(500) NOT NULL, answer VARCHAR(1000), status VARCHAR(10) NOT NULL, created_at DATETIME(6) NOT NULL,
                  answered_at DATETIME(6), answered_by VARCHAR(50))""");
        sql("CREATE TABLE order_events (id BIGINT AUTO_INCREMENT PRIMARY KEY, order_id BIGINT, to_state VARCHAR(20), created_at DATETIME(6))");
        sql("""
                CREATE TABLE mp_disputes (id BIGINT AUTO_INCREMENT PRIMARY KEY, company_id BIGINT, seller_id BIGINT, order_id BIGINT,
                  status VARCHAR(20), created_at DATETIME(6))""");
        sql("""
                CREATE TABLE mp_offers (id BIGINT PRIMARY KEY, company_id BIGINT, seller_id BIGINT, sku_id BIGINT, currency CHAR(3),
                  price DECIMAL(19,4), available_quantity INT, handling_days INT, item_condition VARCHAR(20), status VARCHAR(20))""");
        sql("""
                CREATE TABLE payment_types (id_payment_type BIGINT PRIMARY KEY, name VARCHAR(80), provider VARCHAR(20), kind VARCHAR(20),
                  active TINYINT(1), position INT, deleted TINYINT(1) DEFAULT 0)""");
        sql("""
                CREATE TABLE product_orders (id_product_order BIGINT AUTO_INCREMENT PRIMARY KEY, order_id BIGINT, product_name VARCHAR(255),
                  sku_code VARCHAR(64), quantity INT, unit_price DECIMAL(15,2), total DECIMAL(15,2), deleted TINYINT(1) DEFAULT 0,
                  product_id BIGINT, sku_id BIGINT, offer_id BIGINT)""");
        sql("""
                CREATE TABLE payments (id_payment BIGINT AUTO_INCREMENT PRIMARY KEY, order_id BIGINT, status VARCHAR(20),
                  checkout_url VARCHAR(500), expires_at DATETIME(6), deleted TINYINT(1) DEFAULT 0)""");
        sql("""
                CREATE TABLE storefront_access (purchase_id BIGINT PRIMARY KEY, company_id BIGINT NOT NULL, token_hash CHAR(64) NOT NULL,
                  email VARCHAR(160), created_at DATETIME(6) NOT NULL, UNIQUE KEY uk_storefront_access_token (token_hash))""");
        sql("""
                CREATE TABLE storefront_shipping_rates (id BIGINT AUTO_INCREMENT PRIMARY KEY, company_id BIGINT NOT NULL,
                  state VARCHAR(80), city VARCHAR(120), state_key VARCHAR(80) NOT NULL DEFAULT '', city_key VARCHAR(120) NOT NULL DEFAULT '',
                  amount DECIMAL(15,2) NOT NULL, free_from DECIMAL(15,2), min_days INT, max_days INT, active TINYINT(1) NOT NULL DEFAULT 1,
                  updated_by VARCHAR(64), updated_by_name VARCHAR(120), updated_at DATETIME(6) NOT NULL,
                  UNIQUE KEY uk_storefront_shipping_rates_place (company_id, state_key, city_key))""");
        sql("""
                CREATE TABLE product_reviews (id BIGINT AUTO_INCREMENT PRIMARY KEY, id_product BIGINT, rating INT,
                  is_approved TINYINT(1), deleted TINYINT(1) DEFAULT 0)""");
        store = new StorefrontJdbcAdapter(jdbc);

        sql("INSERT INTO categories VALUES (1, 'Ropa', 'ropa', 0), (2, 'Hogar', 'hogar', 0)");
        sql("INSERT INTO brands (id_brand, name, description, slug) VALUES (1, 'Andes', 'Hecho en los Andes', 'andes'), (2, 'Vacía', NULL, 'vacia')");
        // 10: stock propio; 20: solo oferta externa; 30: sin nada que vender; 40: borrador; 50: oferta de otra empresa
        sql("""
                INSERT INTO products VALUES (10, 'Camisa de lino', 'Fresca 100% lino', 'camisa-lino', 'ACTIVE', NULL, 1, 1, 0),
                  (20, 'Mesa auxiliar', 'Madera', 'mesa-auxiliar', 'ACTIVE', NULL, 2, 1, 0),
                  (30, 'Lámpara', NULL, 'lampara', 'ACTIVE', NULL, 2, 1, 0),
                  (40, 'Borrador', NULL, 'borrador', 'DRAFT', NULL, 1, 1, 0),
                  (50, 'Silla', NULL, 'silla', 'ACTIVE', NULL, 2, 1, 0)""");
        sql("""
                INSERT INTO product_skus VALUES (11, 10, 'CAM-M', 'Talla M', NULL, 1, 120000, 150000, 1, 0),
                  (12, 10, 'CAM-L', 'Talla L', NULL, 0, 120000, NULL, 1, 0),
                  (21, 20, 'MES-1', 'Única', NULL, 1, 300000, NULL, 1, 0),
                  (31, 30, 'LAM-1', 'Única', NULL, 1, 90000, NULL, 1, 0),
                  (41, 40, 'BOR-1', 'Única', NULL, 1, 10000, NULL, 1, 0),
                  (51, 50, 'SIL-1', 'Única', NULL, 1, 80000, NULL, 1, 0)""");
        sql("INSERT INTO product_images VALUES (1, 10, 'https://img/b.jpg', 2, 0), (2, 10, 'https://img/a.jpg', 1, 0), (3, 10, 'https://img/x.jpg', 0, 1)");
        sql("INSERT INTO warehouses VALUES (1, 1, 1, 'ALMACEN', 0), (2, 1, 0, 'ALMACEN', 0), (3, 1, 1, 'CONSIGNACION', 0)");
        sql("""
                INSERT INTO stock_items (sku_id, warehouse_id, on_hand, reserved) VALUES (11, 1, 8, 3), (11, 2, 50, 0), (12, 3, 9, 0),
                  (31, 2, 4, 0), (41, 1, 5, 0)""");
        sql("""
                INSERT INTO mp_sellers (id, company_id, kind, legal_name, trade_name, status, city, description, website, approved_at,
                  doc_number, email) VALUES
                  (1, 5, 'EXTERNAL', 'Moda Andina SAS', 'Moda Andina', 'APPROVED', 'Medellín', 'Ropa de lino', 'https://modaandina.co',
                   '2025-03-10 12:00:00', '900123456', 'ventas@modaandina.co'),
                  (2, 5, 'EXTERNAL', 'Suspendido SAS', NULL, 'SUSPENDED', NULL, NULL, NULL, NULL, NULL, NULL),
                  (3, 6, 'EXTERNAL', 'Otra', NULL, 'APPROVED', NULL, NULL, NULL, NULL, NULL, NULL)""");
        sql("""
                INSERT INTO mp_offers VALUES (90, 5, 1, 11, 'COP', 99000, 4, 2, 'NEW', 'ACTIVE'),
                  (91, 5, 1, 21, 'COP', 280000, 1, 3, 'USED', 'ACTIVE'),
                  (92, 5, 2, 31, 'COP', 85000, 5, 1, 'NEW', 'ACTIVE'),
                  (93, 6, 3, 51, 'COP', 70000, 5, 1, 'NEW', 'ACTIVE'),
                  (94, 5, 1, 12, 'COP', 110000, 0, 1, 'NEW', 'ACTIVE')""");
        sql("""
                INSERT INTO payment_types VALUES (5, 'Wompi', 'WOMPI', 'GATEWAY', 1, 60, 0), (6, 'Efectivo', NULL, 'CASH', 1, 10, 0),
                  (7, 'Mercado Pago', 'MERCADO_PAGO', 'GATEWAY', 0, 70, 0)""");
        // Camisa: 5 y 4 (promedio 4,5). Mesa: 3 aprobada y una de 1 sin aprobar (promedio 3).
        sql("INSERT INTO product_reviews (id_product, rating, is_approved, deleted) VALUES (10, 5, 1, 0), (10, 4, 1, 0), (20, 3, 1, 0),"
                + " (20, 1, 0, 0), (20, 1, 1, 1)");
    }

    static StorefrontReadStore.SearchFilter marketplace(boolean deals, String condition, Integer minRating) {
        return new StorefrontReadStore.SearchFilter(null, null, null, null, null, null, deals, condition, minRating);
    }

    @Test
    void filtersByDealsConditionAndRatingAndSortsByDiscount() {
        // Camisa: desde 99.000 (oferta) y antes 150.000 → en oferta. Mesa: sin precio antes.
        assertThat(store.search(COMPANY, "COP", marketplace(true, null, null), "NEWEST", 0, 10).ids()).containsExactly(10L);
        assertThat(store.search(COMPANY, "COP", marketplace(false, null, null), "DISCOUNT", 0, 10).ids()).containsExactly(10L, 20L);
        // Lo propio de la tienda cuenta como nuevo; la mesa solo tiene una oferta usada.
        assertThat(store.search(COMPANY, "COP", marketplace(false, "NEW", null), "NAME", 0, 10).ids()).containsExactly(10L);
        assertThat(store.search(COMPANY, "COP", marketplace(false, "USED", null), "NAME", 0, 10).ids()).containsExactly(20L);
        assertThat(store.search(COMPANY, "COP", marketplace(false, "REFURBISHED", null), "NAME", 0, 10).ids()).isEmpty();
        // Solo reseñas aprobadas y no borradas.
        assertThat(store.search(COMPANY, "COP", marketplace(false, null, 4), "NAME", 0, 10).ids()).containsExactly(10L);
        assertThat(store.search(COMPANY, "COP", marketplace(false, null, 3), "NAME", 0, 10).ids()).containsExactly(10L, 20L);
        assertThat(store.search(COMPANY, "COP", marketplace(true, "USED", null), "NAME", 0, 10).total()).isZero();
    }

    @Test
    void facetsCountEachGroupWithoutItsOwnFilter() {
        var all = store.facets(COMPANY, "COP", marketplace(false, null, null));
        assertThat(all.categories()).extracting(c -> c.name() + ":" + c.products()).containsExactly("Hogar:1", "Ropa:1");
        assertThat(all.brands()).extracting(b -> b.name() + ":" + b.products()).containsExactly("Andes:2");
        assertThat(all.deals()).isEqualTo(1);
        assertThat(all.conditions()).containsEntry("NEW", 1L).containsEntry("USED", 1L).containsEntry("REFURBISHED", 0L);
        assertThat(all.rating4()).isEqualTo(1);
        assertThat(all.rating3()).isEqualTo(2);

        // Con "usado" elegido: las condiciones se cuentan sin ese filtro; lo demás, dentro de los usados.
        var used = store.facets(COMPANY, "COP", marketplace(false, "USED", null));
        assertThat(used.conditions()).containsEntry("NEW", 1L).containsEntry("USED", 1L);
        assertThat(used.deals()).isZero();
        assertThat(used.brands()).extracting(b -> b.name() + ":" + b.products()).containsExactly("Andes:1");
        assertThat(used.categories()).extracting(c -> c.name() + ":" + c.products()).containsExactly("Hogar:1");
        assertThat(used.rating4()).isZero();
        assertThat(used.rating3()).isEqualTo(1);
    }

    @Test
    void onlyProductsWithSomethingToSellAreVisible() {
        var page = store.search(COMPANY, "COP", null, null, "NEWEST", 0, 10);
        assertThat(page.ids()).containsExactly(20L, 10L);
        assertThat(page.total()).isEqualTo(2);
        assertThat(store.search(COMPANY, "COP", StorefrontRules.likePattern("lino"), null, "NAME", 0, 10).ids()).containsExactly(10L);
        assertThat(store.search(COMPANY, "COP", StorefrontRules.likePattern("MES-1"), null, "NAME", 0, 10).ids()).containsExactly(20L);
        // Los comodines del comprador se buscan literalmente.
        assertThat(store.search(COMPANY, "COP", StorefrontRules.likePattern("100%"), null, "NAME", 0, 10).ids()).containsExactly(10L);
        assertThat(store.search(COMPANY, "COP", StorefrontRules.likePattern("10_"), null, "NAME", 0, 10).ids()).isEmpty();
        assertThat(store.search(COMPANY, "COP", null, 2L, "NAME", 0, 10).ids()).containsExactly(20L);
        assertThat(store.search(6, "COP", null, null, "NAME", 0, 10).ids()).containsExactly(10L, 50L);
        assertThat(store.categories(COMPANY, "COP")).extracting(c -> c.name() + ":" + c.products()).containsExactly("Hogar:1", "Ropa:1");
    }

    @Test
    void filtersByBrandAndFromPriceAndSortsByPrice() {
        // Desde: camisa 99.000 (oferta más barata que su precio propio 120.000); mesa 280.000 (solo oferta).
        assertThat(search(null, new BigDecimal("100000"), null, "NEWEST")).containsExactly(20L);
        assertThat(search(null, null, new BigDecimal("100000"), "NEWEST")).containsExactly(10L);
        assertThat(search(null, new BigDecimal("99000"), new BigDecimal("99000"), "NEWEST")).containsExactly(10L);
        assertThat(search(null, new BigDecimal("300000"), null, "NEWEST")).isEmpty();
        assertThat(search(null, null, null, "PRICE_ASC")).containsExactly(10L, 20L);
        assertThat(search(null, null, null, "PRICE_DESC")).containsExactly(20L, 10L);
        assertThat(search(1L, null, null, "NAME")).containsExactly(10L, 20L);
        assertThat(search(2L, null, null, "NAME")).isEmpty();
        assertThat(store.search(COMPANY, "COP", new StorefrontReadStore.SearchFilter(null, null, 1L, new BigDecimal("100000"), null),
                "NAME", 0, 10).total()).isEqualTo(1);
        assertThat(store.brands(COMPANY, "COP")).extracting(b -> b.name() + ":" + b.products() + ":" + b.slug())
                .containsExactly("Andes:2:andes");
    }

    @Test
    void brandAndSellerProfiles() {
        assertThat(store.brand(COMPANY, "COP", "andes")).hasValueSatisfying(b -> {
            assertThat(b.name()).isEqualTo("Andes");
            assertThat(b.description()).isEqualTo("Hecho en los Andes");
            assertThat(b.products()).isEqualTo(2);
        });
        assertThat(store.brand(COMPANY, "COP", "1")).hasValueSatisfying(b -> assertThat(b.slug()).isEqualTo("andes"));
        assertThat(store.brand(COMPANY, "COP", "vacia")).isEmpty(); // sin productos a la venta
        assertThat(store.brand(COMPANY, "COP", "no-existe")).isEmpty();

        // Vendedor 1: ofertas a la venta en la camisa (sku 11) y la mesa (sku 21); la 94 no tiene cantidad.
        assertThat(store.seller(COMPANY, "COP", 1)).hasValueSatisfying(m -> {
            assertThat(m.name()).isEqualTo("Moda Andina");
            assertThat(m.city()).isEqualTo("Medellín");
            assertThat(m.website()).isEqualTo("https://modaandina.co");
            assertThat(m.approvedAt().getYear()).isEqualTo(2025);
            assertThat(m.products()).isEqualTo(2);
        });
        assertThat(store.seller(COMPANY, "COP", 2)).isEmpty(); // suspendido
        assertThat(store.seller(COMPANY, "COP", 3)).isEmpty(); // de otra empresa
        assertThat(store.seller(6, "COP", 1)).isEmpty();
        assertThat(store.search(COMPANY, "COP", new StorefrontReadStore.SearchFilter(null, null, null, null, null, 1L), "NAME", 0, 10)
                .ids()).containsExactly(10L, 20L);
        assertThat(store.search(COMPANY, "COP", new StorefrontReadStore.SearchFilter(null, null, null, null, null, 2L), "NAME", 0, 10)
                .ids()).isEmpty(); // su única oferta es de un vendedor suspendido: nada a la venta
        assertThat(store.offers(COMPANY, "COP", List.of(11L))).extracting(o -> o.sellerId()).containsExactly(1L);
        assertThat(store.products(List.of(10L)).get(10L).brandSlug()).isEqualTo("andes");
    }

    private List<Long> search(Long brand, BigDecimal min, BigDecimal max, String sort) {
        return store.search(COMPANY, "COP", new StorefrontReadStore.SearchFilter(null, null, brand, min, max), sort, 0, 10).ids();
    }

    @Test
    void skusOffersImagesAndSlug() {
        assertThat(store.productBySlug("camisa-lino")).contains(10L);
        assertThat(store.productBySlug("10")).contains(10L);
        assertThat(store.productBySlug("borrador")).isEmpty();
        var skus = store.skus(List.of(10L));
        assertThat(skus).extracting(s -> s.code() + ":" + s.ownAvailable()).containsExactly("CAM-M:5", "CAM-L:0");
        assertThat(store.offers(COMPANY, "COP", List.of(11L, 12L, 21L, 31L))).extracting(o -> o.offerId() + ":" + o.sellerName())
                .containsExactly("90:Moda Andina", "91:Moda Andina");
        assertThat(store.images(List.of(10L)).get(10L)).containsExactly("https://img/a.jpg", "https://img/b.jpg");
        assertThat(store.products(List.of(10L)).get(10L).category()).isEqualTo("Ropa");
        assertThat(store.gateways()).extracting(g -> g.name()).containsExactly("Wompi");
    }

    @Test
    void accessLinesAndOpenCheckout() {
        String hash = StorefrontRules.hash(StorefrontRules.newToken());
        store.insert(44, COMPANY, hash, "ana@x.co", Instant.parse("2026-11-09T15:00:00Z"));
        assertThat(store.find(hash)).hasValueSatisfying(a -> assertThat(a.purchaseId()).isEqualTo(44));
        assertThat(store.find(StorefrontRules.hash("otro"))).isEmpty();
        sql("INSERT INTO product_orders (order_id, product_name, sku_code, quantity, unit_price, total, product_id, sku_id, offer_id)"
                + " VALUES (100, 'Camisa', 'CAM-M', 2, 50000, 100000, 10, 11, 90)");
        assertThat(store.orderLines(List.of(100L))).singleElement().satisfies(l -> {
            assertThat(l.total()).isEqualByComparingTo("100000");
            assertThat(l.skuId()).isEqualTo(11L);
            assertThat(l.offerId()).isEqualTo(90L);
            assertThat(l.productSlug()).isEqualTo("camisa-lino");
        });
        jdbc.update("INSERT INTO payments (order_id, status, checkout_url, expires_at) VALUES (100, 'PENDING', 'https://old', :old),"
                        + " (100, 'PENDING', 'https://new', :later)",
                new MapSqlParameterSource("old", "2026-11-09 14:00:00").addValue("later", "2026-11-09 16:00:00"));
        assertThat(store.openCheckout(List.of(100L), Instant.parse("2026-11-09T15:00:00Z"))).contains("https://new");
        assertThat(store.openCheckout(List.of(100L), Instant.parse("2026-11-09T17:00:00Z"))).isEmpty();
        assertThat(new BigDecimal("1")).isNotNull();
    }

    @Test
    void pricesByCompany() {
        assertThat(store.ownPrices(List.of(11L, 41L))).containsOnlyKeys(11L); // 41 es de un producto en borrador
        assertThat(store.offerPrices(COMPANY, "COP", List.of(90L, 93L))).containsOnlyKeys(90L); // 93 es de otra empresa

    }

    @Test
    void reputationCountsOnlyWhatDependsOnTheSeller() {
        // Vendedor 1: 3 entregados (2 a tiempo, uno a las 22:00 de Bogotá del día límite; 1 tarde), 1 cancelado ya pagado, 1 cancelado sin pagar,
        // 1 entregado de hace dos años (fuera de la ventana) y 1 borrado.
        sql("""
                INSERT INTO orders (id_order, seller_id, state, shipped_at, ship_by, created_at, deleted) VALUES
                  (501, 1, 'DELIVERED', '2026-11-02 15:00:00', '2026-11-02', '2026-11-01 10:00:00', 0),
                  (502, 1, 'DELIVERED', '2026-11-05 03:00:00', '2026-11-04', '2026-11-02 10:00:00', 0),
                  (503, 1, 'DELIVERED', '2026-11-06 09:00:00', '2026-11-04', '2026-11-02 10:00:00', 0),
                  (504, 1, 'CANCELLED', NULL, '2026-11-05', '2026-11-03 10:00:00', 0),
                  (505, 1, 'CANCELLED', NULL, NULL, '2026-11-03 10:00:00', 0),
                  (506, 1, 'DELIVERED', '2024-11-02 15:00:00', '2024-11-02', '2024-11-01 10:00:00', 0),
                  (507, 1, 'DELIVERED', NULL, NULL, '2026-11-01 10:00:00', 1)""");
        sql("INSERT INTO order_events (order_id, to_state, created_at) VALUES (504, 'PAID', '2026-11-03 10:05:00'),"
                + " (504, 'CANCELLED', '2026-11-04 10:00:00'), (505, 'CANCELLED', '2026-11-04 10:00:00')");
        sql("INSERT INTO mp_disputes (company_id, seller_id, order_id, status, created_at) VALUES"
                + " (5, 1, 501, 'RESOLVED_BUYER', '2026-11-10 10:00:00'), (5, 1, 502, 'RESOLVED_SELLER', '2026-11-10 10:00:00'),"
                + " (6, 1, 503, 'RESOLVED_BUYER', '2026-11-10 10:00:00')");

        var rows = store.reputations(COMPANY, List.of(1L, 2L), java.time.LocalDateTime.parse("2025-11-27T00:00:00"));

        assertThat(rows).containsOnlyKeys(1L);
        assertThat(rows.get(1L)).isEqualTo(new StorefrontReadStore.ReputationRow(1, 3, 1, 3, 2, 1));
        assertThat(store.reputations(6, List.of(1L), java.time.LocalDateTime.parse("2025-11-27T00:00:00"))).isEmpty();
    }

    @Test
    void questionsArePublishedOnlyOnceAnsweredAndPerCompany() {
        var questions = new com.essenza.draco.modules.sales.infrastructure.outbound.repositories.storefront.StorefrontQuestionJdbcStore(jdbc);
        long first = questions.insert(COMPANY, 10, "¿Viene en talla L?", Instant.parse("2026-11-01T10:00:00Z"));
        long second = questions.insert(COMPANY, 10, "¿Es de lino puro?", Instant.parse("2026-11-01T11:00:00Z"));
        questions.insert(6, 10, "¿Otra empresa?", Instant.parse("2026-11-01T12:00:00Z"));

        assertThat(questions.answered(COMPANY, 10, 0, 5).total()).isZero();
        assertThat(questions.byStatus(COMPANY, "PENDING", 0, 20).rows()).extracting(r -> r.id()).containsExactly(first, second);

        assertThat(questions.resolve(COMPANY, first, "PENDING", "ANSWERED", "Sí, de la S a la XL", "u1",
                Instant.parse("2026-11-02T10:00:00Z"))).isTrue();
        assertThat(questions.resolve(COMPANY, first, "PENDING", "HIDDEN", null, "u1", Instant.parse("2026-11-02T11:00:00Z")))
                .isFalse(); // ya no estaba pendiente
        assertThat(questions.resolve(6, second, "PENDING", "ANSWERED", "x", "u1", Instant.parse("2026-11-02T11:00:00Z")))
                .isFalse(); // otra empresa

        var page = questions.answered(COMPANY, 10, 0, 5);
        assertThat(page.total()).isEqualTo(1);
        assertThat(page.rows()).singleElement().satisfies(r -> {
            assertThat(r.answer()).isEqualTo("Sí, de la S a la XL");
            assertThat(r.productSlug()).isEqualTo("camisa-lino");
            assertThat(r.answeredAt()).isEqualTo(Instant.parse("2026-11-02T10:00:00Z"));
        });
        assertThat(questions.find(6, first)).isEmpty();
    }
}
