package com.essenza.draco.modules.sales.infrastructure.outbound.repositories.storefront;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.essenza.draco.modules.sales.application.output.storefront.StorefrontAccessStore;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore;

/** Lecturas de la tienda pública y enlaces de seguimiento (JDBC). Todo con parámetros: nada se concatena del usuario. */
@Repository
public class StorefrontJdbcAdapter implements StorefrontReadStore, StorefrontAccessStore {

    /**
     * Unidades propias vendibles en línea: bodegas activas que venden en línea (sin consignación, que es de terceros). Los
     * servicios con agenda activos no llevan stock: cuentan como disponibles (su cupo lo da la agenda).
     */
    static final String OWN_AVAILABLE = """
            (CASE WHEN EXISTS (SELECT 1 FROM service_offerings so WHERE so.product_id = s.product_id AND so.active = 1) THEN 10 ELSE
            (SELECT COALESCE(SUM(GREATEST(si.on_hand - si.reserved, 0)), 0) FROM stock_items si
               JOIN warehouses w ON w.id_warehouse = si.warehouse_id
              WHERE si.sku_id = s.id_sku AND si.deleted = 0 AND w.deleted = 0 AND w.active = 1 AND w.allow_online = 1
                AND w.warehouse_type <> 'CONSIGNACION') END)""";
    /** Igual que las ofertas a la venta del marketplace: activas, con cantidad, de vendedores externos aprobados. */
    static final String OFFER_EXISTS = """
            EXISTS (SELECT 1 FROM mp_offers o JOIN mp_sellers m ON m.id = o.seller_id
                     WHERE o.sku_id = s.id_sku AND o.company_id = :company AND o.status = 'ACTIVE' AND o.available_quantity > 0
                       AND o.currency = :currency AND m.company_id = :company AND m.kind = 'EXTERNAL' AND m.status = 'APPROVED')""";
    static final String SELLABLE_SKU = "s.deleted = 0 AND s.active = 1 AND (" + OWN_AVAILABLE + " > 0 OR " + OFFER_EXISTS + ")";
    /** Productos con al menos una oferta a la venta de ese vendedor (:seller). */
    static final String SELLER_PRODUCT = """
            EXISTS (SELECT 1 FROM product_skus s JOIN mp_offers o ON o.sku_id = s.id_sku
                     WHERE s.product_id = p.id_product AND s.deleted = 0 AND s.active = 1 AND o.seller_id = :seller
                       AND o.company_id = :company AND o.status = 'ACTIVE' AND o.available_quantity > 0 AND o.currency = :currency)""";
    static final String VISIBLE_PRODUCT = """
            p.deleted = 0 AND p.status = 'ACTIVE'
              AND EXISTS (SELECT 1 FROM product_skus s WHERE s.product_id = p.id_product AND """ + " " + SELLABLE_SKU + ")";

    /** Tope para el LEAST cuando un lado no tiene precio (sin unidades propias o sin ofertas). */
    private static final String NO_PRICE = "999999999999";
    /**
     * "Desde" del producto, igual que la tarjeta: el menor precio entre los SKU propios con unidades en línea y las
     * ofertas activas de vendedores aprobados. Sirve para filtrar y ordenar por precio.
     */
    static final String FROM_PRICE = "LEAST(COALESCE((SELECT MIN(s.price) FROM product_skus s WHERE s.product_id = p.id_product"
            + " AND s.deleted = 0 AND s.active = 1 AND " + OWN_AVAILABLE + " > 0), " + NO_PRICE + "),"
            + " COALESCE((SELECT MIN(o.price) FROM mp_offers o JOIN mp_sellers m ON m.id = o.seller_id"
            + " JOIN product_skus s ON s.id_sku = o.sku_id WHERE s.product_id = p.id_product AND s.deleted = 0 AND s.active = 1"
            + " AND o.company_id = :company AND o.status = 'ACTIVE' AND o.available_quantity > 0 AND o.currency = :currency"
            + " AND m.company_id = :company AND m.kind = 'EXTERNAL' AND m.status = 'APPROVED'), " + NO_PRICE + "))";

    private static final Logger log = LoggerFactory.getLogger(StorefrontJdbcAdapter.class);
    /** Búsquedas más lentas que esto quedan en el log (para ver cuándo hace falta el índice o un índice nuevo). */
    static final long SLOW_MS = 300;

    private final NamedParameterJdbcTemplate jdbc;
    /** Índice de lectura del catálogo; sin él (pruebas, o apagado) todo se consulta en vivo. */
    private StorefrontSearchIndexJdbc index;

    public StorefrontJdbcAdapter(NamedParameterJdbcTemplate marketplaceJdbc) {
        this.jdbc = marketplaceJdbc;
    }

    @Autowired(required = false)
    void setSearchIndex(StorefrontSearchIndexJdbc index) {
        this.index = index;
    }

    private static void logIfSlow(String what, long started, boolean indexed, SearchFilter filter) {
        long ms = (System.nanoTime() - started) / 1_000_000;
        if (ms >= SLOW_MS) {
            log.warn("Catálogo lento: {} en {} ms ({}; texto={}, categoría={}, marca={})", what, ms, indexed ? "índice" : "en vivo",
                    filter.like() != null, filter.categoryId(), filter.brands());
        }
    }

    /**
     * Mayor "precio antes" entre los SKU vendibles del producto; hay oferta cuando supera al "desde" (igual que el
     * precio tachado de la tarjeta).
     */
    static final String COMPARE_PRICE = "(SELECT MAX(s.compare_at_price) FROM product_skus s WHERE s.product_id = p.id_product AND "
            + SELLABLE_SKU + ")";
    static final String DEAL = COMPARE_PRICE + " > " + FROM_PRICE;
    /** Fracción de descuento (0 a 1) para ordenar por "mayor descuento"; -1 sin oferta. */
    static final String DISCOUNT = "COALESCE((" + COMPARE_PRICE + " - " + FROM_PRICE + ") / NULLIF(" + COMPARE_PRICE + ", 0), -1)";
    /** Promedio de reseñas aprobadas (las mismas que muestra la tarjeta). */
    static final String RATING = "(SELECT AVG(r.rating) FROM product_reviews r WHERE r.id_product = p.id_product"
            + " AND r.deleted = 0 AND r.is_approved = 1)";
    /** Lo que vende la tienda con sus unidades propias es nuevo; las ofertas declaran su condición. */
    static final List<String> CONDITIONS = List.of("NEW", "USED", "REFURBISHED");

    /** Productos con algo a la venta en la condición :{param}. */
    static String conditionExists(String param) {
        String offer = "EXISTS (SELECT 1 FROM mp_offers o JOIN mp_sellers m ON m.id = o.seller_id"
                + " WHERE o.sku_id = s.id_sku AND o.company_id = :company AND o.status = 'ACTIVE' AND o.available_quantity > 0"
                + " AND o.currency = :currency AND m.company_id = :company AND m.kind = 'EXTERNAL' AND m.status = 'APPROVED'"
                + " AND o.item_condition = :" + param + ")";
        String own = "(:" + param + " = 'NEW' AND " + OWN_AVAILABLE + " > 0)";
        return "EXISTS (SELECT 1 FROM product_skus s WHERE s.product_id = p.id_product AND s.deleted = 0 AND s.active = 1"
                + " AND (" + own + " OR " + offer + "))";
    }

    /**
     * El producto tiene alguna de las opciones :{param} (en su ficha o en alguna variante activa). Usa las llaves primarias
     * de product_attribute_values (producto, atributo) y sku_attribute_values (SKU, atributo).
     */
    static String hasOption(String param) {
        return "(EXISTS (SELECT 1 FROM product_attribute_values av WHERE av.product_id = p.id_product AND av.option_id IN (:" + param + "))"
                + " OR EXISTS (SELECT 1 FROM sku_attribute_values sv JOIN product_skus sk ON sk.id_sku = sv.sku_id"
                + " WHERE sk.product_id = p.id_product AND sk.deleted = 0 AND sk.active = 1 AND sv.option_id IN (:" + param + ")))";
    }

    /** La fila de opción (ao) está en el producto o en alguna de sus variantes activas (para contar por opción). */
    static final String HAS_OPTION_ROW = "(EXISTS (SELECT 1 FROM product_attribute_values av WHERE av.product_id = p.id_product"
            + " AND av.attribute_id = a.id_attribute AND av.option_id = ao.id_option)"
            + " OR EXISTS (SELECT 1 FROM sku_attribute_values sv JOIN product_skus sk ON sk.id_sku = sv.sku_id"
            + " WHERE sk.product_id = p.id_product AND sk.deleted = 0 AND sk.active = 1 AND sv.attribute_id = a.id_attribute"
            + " AND sv.option_id = ao.id_option))";

    /** Opciones de atributos pedidas: una condición por atributo (alguna de sus opciones), todas a la vez. */
    private static void appendAttributes(StringBuilder where, SearchFilter filter, MapSqlParameterSource p) {
        int i = 0;
        for (Map.Entry<Long, List<Long>> group : filter.attributes().entrySet()) {
            String param = "attr" + i++;
            where.append(" AND ").append(hasOption(param));
            p.addValue(param, group.getValue());
        }
    }

    /** WHERE de la búsqueda pública con sus parámetros (empresa y moneda incluidas). */
    private static StringBuilder where(SearchFilter filter, MapSqlParameterSource p) {
        StringBuilder where = new StringBuilder(" WHERE ").append(VISIBLE_PRODUCT);
        String like = filter.like();
        if (like != null) {
            where.append(" AND (p.name LIKE :like OR p.description LIKE :like OR EXISTS (SELECT 1 FROM product_skus x"
                    + " WHERE x.product_id = p.id_product AND x.deleted = 0 AND (x.code LIKE :like OR x.name LIKE :like)))");
            p.addValue("like", like);
        }
        if (filter.categoryId() != null) {
            where.append(" AND p.category_id = :category");
            p.addValue("category", filter.categoryId());
        }
        List<Long> brands = filter.brands();
        if (!brands.isEmpty()) {
            where.append(" AND p.brand_id IN (:brands)");
            p.addValue("brands", brands);
        }
        if (filter.sellerId() != null) {
            where.append(" AND ").append(SELLER_PRODUCT);
            p.addValue("seller", filter.sellerId());
        }
        if (filter.minPrice() != null) {
            where.append(" AND ").append(FROM_PRICE).append(" >= :minPrice");
            p.addValue("minPrice", filter.minPrice());
        }
        if (filter.maxPrice() != null) {
            where.append(" AND ").append(FROM_PRICE).append(" <= :maxPrice");
            p.addValue("maxPrice", filter.maxPrice());
        }
        if (filter.deals()) {
            where.append(" AND ").append(DEAL);
        }
        if (filter.condition() != null) {
            where.append(" AND ").append(conditionExists("condition"));
            p.addValue("condition", filter.condition());
        }
        if (filter.minRating() != null) {
            where.append(" AND ").append(RATING).append(" >= :minRating");
            p.addValue("minRating", filter.minRating());
        }
        appendAttributes(where, filter, p);
        return where;
    }

    private static MapSqlParameterSource params(long companyId, String currency) {
        return new MapSqlParameterSource("company", companyId).addValue("currency", currency);
    }

    @Override
    public ProductPage search(long companyId, String currency, SearchFilter filter, String sort, int offset, int limit) {
        long started = System.nanoTime();
        boolean indexed = index != null && index.serves(companyId, currency, filter);
        ProductPage page = indexed ? index.search(companyId, currency, filter, sort, offset, limit)
                : liveSearch(companyId, currency, filter, sort, offset, limit);
        logIfSlow("búsqueda", started, indexed, filter);
        return page;
    }

    private ProductPage liveSearch(long companyId, String currency, SearchFilter filter, String sort, int offset, int limit) {
        MapSqlParameterSource p = params(companyId, currency);
        StringBuilder where = where(filter, p);
        Long total = jdbc.queryForObject("SELECT COUNT(*) FROM products p" + where, p, Long.class);
        String order = switch (sort == null ? "NEWEST" : sort) {
            case "NAME" -> " ORDER BY p.name, p.id_product";
            case "PRICE_ASC" -> " ORDER BY " + FROM_PRICE + ", p.id_product DESC";
            case "PRICE_DESC" -> " ORDER BY " + FROM_PRICE + " DESC, p.id_product DESC";
            case "DISCOUNT" -> " ORDER BY " + DISCOUNT + " DESC, p.id_product DESC";
            default -> " ORDER BY p.id_product DESC";
        };
        p.addValue("limit", limit).addValue("offset", offset);
        List<Long> ids = jdbc.queryForList("SELECT p.id_product FROM products p" + where + order + " LIMIT :limit OFFSET :offset", p,
                Long.class);
        return new ProductPage(ids, total == null ? 0 : total);
    }

    /** Tope de opciones por grupo (las de más productos primero). */
    static final int MAX_FACET_OPTIONS = 30;

    @Override
    public Facets facets(long companyId, String currency, SearchFilter filter) {
        long started = System.nanoTime();
        boolean indexed = index != null && index.serves(companyId, currency, filter);
        Facets facets = indexed ? index.facets(companyId, currency, filter) : liveFacets(companyId, currency, filter);
        if (filter.categoryId() != null) {
            facets = facets.withAttributes(attributeFacets(companyId, currency, filter));
        }
        logIfSlow("conteos", started, indexed, filter);
        return facets;
    }

    /** Tope de atributos filtrables por búsqueda (los primeros de la plantilla). */
    static final int MAX_ATTRIBUTE_FACETS = 8;

    /**
     * Opciones de los atributos filtrables (tipo opción, {@code filterable} en la plantilla del producto) con cuántos
     * productos de la búsqueda tiene cada una. Solo con una categoría elegida: así los atributos son los de ese tipo de
     * producto y la consulta se mantiene acotada. Cada atributo se cuenta con los demás filtros aplicados pero sin sus
     * propias opciones (igual que las marcas).
     */
    List<AttributeFacet> attributeFacets(long companyId, String currency, SearchFilter filter) {
        MapSqlParameterSource p = params(companyId, currency);
        StringBuilder where = where(filter.withoutAttributes(), p);
        int i = 0;
        for (Map.Entry<Long, List<Long>> group : filter.attributes().entrySet()) {
            String param = "attr" + i;
            String own = "own" + i++;
            where.append(" AND (a.id_attribute = :").append(own).append(" OR ").append(hasOption(param)).append(")");
            p.addValue(param, group.getValue()).addValue(own, group.getKey());
        }
        Map<Long, AttributeFacet> found = new LinkedHashMap<>();
        jdbc.query("SELECT a.id_attribute, a.name, ao.id_option, ao.value, COUNT(*) FROM products p"
                + " JOIN template_attributes ta ON ta.template_id = p.template_id AND ta.filterable = 1"
                + " JOIN attributes a ON a.id_attribute = ta.attribute_id AND a.deleted = 0 AND a.data_type = 'OPTION'"
                + " JOIN attribute_options ao ON ao.attribute_id = a.id_attribute"
                + where + " AND " + HAS_OPTION_ROW
                + " GROUP BY a.id_attribute, a.name, ao.id_option, ao.value, ao.position"
                + " ORDER BY MIN(ta.position), a.name, ao.position, ao.value", p, rs -> {
                    long attribute = rs.getLong(1);
                    String name = rs.getString(2);
                    if (!found.containsKey(attribute) && found.size() >= MAX_ATTRIBUTE_FACETS) {
                        return;
                    }
                    AttributeFacet facet = found.computeIfAbsent(attribute, k -> new AttributeFacet(attribute, name, new ArrayList<>()));
                    if (facet.options().size() < MAX_FACET_OPTIONS) {
                        facet.options().add(new FacetCount(rs.getLong(3), rs.getString(4), rs.getLong(5)));
                    }
                });
        return List.copyOf(found.values());
    }

    /** Estados de pedido que cuentan como compra hecha (pagada en adelante). */
    static final List<String> PAID_STATES = List.of("PAID", "PROCESSING", "READY", "SHIPPED", "DELIVERED");
    /** Compras recientes del producto que se miran para "comprados juntos" (acota la consulta en productos muy vendidos). */
    static final int TOGETHER_BASKETS_SCANNED = 2000;

    @Override
    public List<Long> boughtTogether(long companyId, String currency, long productId, LocalDateTime since, int minBaskets, int limit) {
        MapSqlParameterSource p = params(companyId, currency).addValue("product", productId).addValue("states", PAID_STATES)
                .addValue("since", since).addValue("min", minBaskets).addValue("limit", limit);
        // b: compras con el producto (la compra repartida entre vendedores, o el pedido suelto); oo: sus pedidos.
        return jdbc.queryForList("SELECT other.product_id FROM (SELECT DISTINCT o.id_order, o.purchase_id,"
                + " COALESCE(o.purchase_id, -o.id_order) AS basket FROM product_orders mine"
                + " JOIN orders o ON o.id_order = mine.order_id"
                + " WHERE mine.product_id = :product AND o.state IN (:states) AND o.created_at >= :since"
                + " ORDER BY o.id_order DESC LIMIT " + TOGETHER_BASKETS_SCANNED + ") b"
                + " JOIN orders oo ON oo.state IN (:states) AND (oo.id_order = b.id_order OR oo.purchase_id = b.purchase_id)"
                + " JOIN product_orders other ON other.order_id = oo.id_order AND other.product_id <> :product"
                + " JOIN products p ON p.id_product = other.product_id"
                + " WHERE " + VISIBLE_PRODUCT
                + " GROUP BY other.product_id HAVING COUNT(DISTINCT b.basket) >= :min"
                + " ORDER BY COUNT(DISTINCT b.basket) DESC, MAX(oo.id_order) DESC LIMIT :limit", p, Long.class);
    }

    @Override
    public Map<Long, Long> optionAttributes(Collection<Long> optionIds) {
        Map<Long, Long> result = new LinkedHashMap<>();
        if (optionIds == null || optionIds.isEmpty()) {
            return result;
        }
        jdbc.query("""
                SELECT ao.id_option, ao.attribute_id FROM attribute_options ao
                  JOIN attributes a ON a.id_attribute = ao.attribute_id AND a.deleted = 0 AND a.data_type = 'OPTION'
                 WHERE ao.id_option IN (:ids)""", new MapSqlParameterSource("ids", optionIds), rs -> {
            result.put(rs.getLong(1), rs.getLong(2));
        });
        return result;
    }

    private Facets liveFacets(long companyId, String currency, SearchFilter filter) {
        MapSqlParameterSource pc = params(companyId, currency);
        List<FacetCount> categories = jdbc.query("SELECT c.id_category, c.name, COUNT(*) FROM products p"
                        + " JOIN categories c ON c.id_category = p.category_id AND c.deleted = 0" + where(filter.without(Facet.CATEGORY), pc)
                        + " GROUP BY c.id_category, c.name ORDER BY COUNT(*) DESC, c.name LIMIT " + MAX_FACET_OPTIONS, pc,
                (rs, i) -> new FacetCount(rs.getLong(1), rs.getString(2), rs.getLong(3)));

        MapSqlParameterSource pb = params(companyId, currency);
        List<FacetCount> brands = jdbc.query("SELECT b.id_brand, b.name, COUNT(*) FROM products p"
                        + " JOIN brands b ON b.id_brand = p.brand_id" + where(filter.without(Facet.BRAND), pb)
                        + " GROUP BY b.id_brand, b.name ORDER BY COUNT(*) DESC, b.name LIMIT " + MAX_FACET_OPTIONS, pb,
                (rs, i) -> new FacetCount(rs.getLong(1), rs.getString(2), rs.getLong(3)));

        MapSqlParameterSource pd = params(companyId, currency);
        Long deals = jdbc.queryForObject("SELECT COUNT(*) FROM products p" + where(filter.without(Facet.DEALS), pd) + " AND " + DEAL, pd,
                Long.class);

        MapSqlParameterSource pk = params(companyId, currency);
        StringBuilder sums = new StringBuilder("SELECT ");
        for (int i = 0; i < CONDITIONS.size(); i++) {
            String param = "cond" + i;
            pk.addValue(param, CONDITIONS.get(i));
            sums.append(i == 0 ? "" : ", ").append("COALESCE(SUM(CASE WHEN ").append(conditionExists(param)).append(" THEN 1 ELSE 0 END), 0)");
        }
        StringBuilder conditionWhere = where(filter.without(Facet.CONDITION), pk);
        Map<String, Long> conditions = new LinkedHashMap<>();
        jdbc.query(sums + " FROM products p" + conditionWhere, pk, rs -> {
            for (int i = 0; i < CONDITIONS.size(); i++) {
                conditions.put(CONDITIONS.get(i), rs.getLong(i + 1));
            }
        });

        MapSqlParameterSource pr = params(companyId, currency);
        long[] ratings = new long[2];
        jdbc.query("SELECT COALESCE(SUM(CASE WHEN " + RATING + " >= 4 THEN 1 ELSE 0 END), 0),"
                + " COALESCE(SUM(CASE WHEN " + RATING + " >= 3 THEN 1 ELSE 0 END), 0) FROM products p"
                + where(filter.without(Facet.RATING), pr), pr, rs -> {
                    ratings[0] = rs.getLong(1);
                    ratings[1] = rs.getLong(2);
                });
        return new Facets(categories, brands, deals == null ? 0 : deals, conditions, ratings[0], ratings[1]);
    }

    @Override
    public Optional<Long> productBySlug(String slugOrId) {
        MapSqlParameterSource p = new MapSqlParameterSource("slug", slugOrId);
        String sql = "SELECT id_product FROM products WHERE deleted = 0 AND status = 'ACTIVE' AND slug = :slug";
        if (slugOrId.matches("\\d{1,18}")) {
            sql = "SELECT id_product FROM products WHERE deleted = 0 AND status = 'ACTIVE' AND (slug = :slug OR id_product = :id)"
                    + " ORDER BY slug = :slug DESC";
            p.addValue("id", Long.valueOf(slugOrId));
        }
        return jdbc.queryForList(sql + " LIMIT 1", p, Long.class).stream().findFirst();
    }

    @Override
    public Map<Long, ProductRow> products(Collection<Long> ids) {
        Map<Long, ProductRow> result = new LinkedHashMap<>();
        if (ids.isEmpty()) {
            return result;
        }
        jdbc.query("""
                SELECT p.id_product, p.slug, p.name, p.description, p.image_url, c.name AS category, b.name AS brand,
                       b.slug AS brand_slug
                  FROM products p
                  LEFT JOIN categories c ON c.id_category = p.category_id
                  LEFT JOIN brands b ON b.id_brand = p.brand_id
                 WHERE p.id_product IN (:ids)""", new MapSqlParameterSource("ids", ids), rs -> {
            result.put(rs.getLong(1), new ProductRow(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getString(4),
                    rs.getString(5), rs.getString(6), rs.getString(7), rs.getString(8)));
        });
        return result;
    }

    @Override
    public List<SkuRow> skus(Collection<Long> productIds) {
        if (productIds.isEmpty()) {
            return List.of();
        }
        return jdbc.query("SELECT s.id_sku, s.product_id, s.code, s.name, s.image_url, s.is_default, s.price, s.compare_at_price, "
                        + OWN_AVAILABLE + " AS own_available FROM product_skus s JOIN products p ON p.id_product = s.product_id"
                        + " WHERE s.product_id IN (:ids) AND s.deleted = 0 AND s.active = 1 AND p.deleted = 0 AND p.status = 'ACTIVE'"
                        + " ORDER BY s.product_id, s.is_default DESC, s.id_sku",
                new MapSqlParameterSource("ids", productIds),
                (rs, i) -> new SkuRow(rs.getLong(1), rs.getLong(2), rs.getString(3), rs.getString(4), rs.getString(5),
                        rs.getBoolean(6), rs.getBigDecimal(7), rs.getBigDecimal(8), rs.getLong(9)));
    }

    @Override
    public List<OfferRow> offers(long companyId, String currency, Collection<Long> skuIds) {
        if (skuIds.isEmpty()) {
            return List.of();
        }
        return jdbc.query("""
                SELECT o.id, o.sku_id, COALESCE(NULLIF(m.trade_name, ''), m.legal_name), o.price, o.available_quantity,
                       o.handling_days, o.item_condition, m.id
                  FROM mp_offers o JOIN mp_sellers m ON m.id = o.seller_id
                 WHERE o.sku_id IN (:skus) AND o.company_id = :company AND o.status = 'ACTIVE' AND o.available_quantity > 0
                   AND o.currency = :currency AND m.company_id = :company AND m.kind = 'EXTERNAL' AND m.status = 'APPROVED'
                 ORDER BY o.sku_id, o.price, o.id""",
                new MapSqlParameterSource("skus", skuIds).addValue("company", companyId).addValue("currency", currency),
                (rs, i) -> new OfferRow(rs.getLong(1), rs.getLong(2), rs.getString(3), rs.getBigDecimal(4), rs.getLong(5),
                        (Integer) rs.getObject(6, Integer.class), rs.getString(7), rs.getLong(8)));
    }

    @Override
    public Map<Long, List<String>> images(Collection<Long> productIds) {
        Map<Long, List<String>> result = new LinkedHashMap<>();
        if (productIds.isEmpty()) {
            return result;
        }
        jdbc.query("""
                SELECT product_id, url FROM product_images WHERE product_id IN (:ids) AND deleted = 0 AND url IS NOT NULL
                 ORDER BY product_id, position, id_image""", new MapSqlParameterSource("ids", productIds), rs -> {
            result.computeIfAbsent(rs.getLong(1), k -> new ArrayList<>()).add(rs.getString(2));
        });
        return result;
    }

    @Override
    public Map<Long, List<SpecRow>> specs(Collection<Long> productIds) {
        Map<Long, List<SpecRow>> result = new LinkedHashMap<>();
        if (productIds.isEmpty()) {
            return result;
        }
        jdbc.query("""
                SELECT pf.product_id, f.name, pf.value,
                       CASE WHEN COUNT(u.id_unit_measurement) = 1 THEN MAX(u.symbol) END,
                       CASE WHEN COUNT(u.id_unit_measurement) = 1 THEN MAX(u.display_decimals) END
                  FROM product_features pf
                  JOIN features f ON f.id_feature = pf.feature_id AND f.deleted = 0
                  LEFT JOIN feature_unit_measurement fu ON fu.id_feature = f.id_feature
                  LEFT JOIN units_measurement u ON u.id_unit_measurement = fu.id_unit_measurement AND u.deleted = 0 AND u.active = 1
                 WHERE pf.product_id IN (:ids) AND pf.deleted = 0
                 GROUP BY pf.product_id, f.id_feature, f.name, pf.value
                 ORDER BY pf.product_id, f.name""", new MapSqlParameterSource("ids", productIds), rs -> {
            result.computeIfAbsent(rs.getLong(1), k -> new ArrayList<>())
                    .add(new SpecRow(rs.getString(2), rs.getDouble(3), rs.getString(4), (Integer) rs.getObject(5, Integer.class)));
        });
        return result;
    }

    @Override
    public List<CategoryRow> categories(long companyId, String currency) {
        if (index != null && index.ready(companyId, currency)) {
            return index.categories(companyId, currency);
        }
        return jdbc.query("""
                SELECT c.id_category, c.name, c.slug, COUNT(*) AS products
                  FROM products p JOIN categories c ON c.id_category = p.category_id AND c.deleted = 0
                 WHERE """ + " " + VISIBLE_PRODUCT + """
                 GROUP BY c.id_category, c.name, c.slug ORDER BY c.name""",
                new MapSqlParameterSource("company", companyId).addValue("currency", currency),
                (rs, i) -> new CategoryRow(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getInt(4)));
    }

    @Override
    public List<BrandRow> brands(long companyId, String currency) {
        if (index != null && index.ready(companyId, currency)) {
            return index.brands(companyId, currency);
        }
        return jdbc.query("""
                SELECT b.id_brand, b.name, COUNT(*) AS products, b.slug
                  FROM products p JOIN brands b ON b.id_brand = p.brand_id
                 WHERE """ + " " + VISIBLE_PRODUCT + """
                 GROUP BY b.id_brand, b.name, b.slug ORDER BY b.name""",
                new MapSqlParameterSource("company", companyId).addValue("currency", currency),
                (rs, i) -> new BrandRow(rs.getLong(1), rs.getString(2), rs.getInt(3), rs.getString(4)));
    }

    @Override
    public Optional<BrandProfileRow> brand(long companyId, String currency, String slugOrId) {
        MapSqlParameterSource p = new MapSqlParameterSource("company", companyId).addValue("currency", currency)
                .addValue("slug", slugOrId).addValue("id", slugOrId.matches("\\d{1,18}") ? Long.valueOf(slugOrId) : -1L);
        String sql = "SELECT b.id_brand, b.name, b.slug, b.description,"
                + " (SELECT COUNT(*) FROM products p WHERE p.brand_id = b.id_brand AND " + VISIBLE_PRODUCT + ") AS products"
                + " FROM brands b WHERE (b.slug = :slug OR b.id_brand = :id) AND b.deleted = 0"
                + " ORDER BY b.slug = :slug DESC LIMIT 1";
        return jdbc.query(sql, p,
                (rs, i) -> new BrandProfileRow(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getInt(5)))
                .stream().filter(b -> b.products() > 0).findFirst();
    }

    @Override
    public Optional<SellerRow> seller(long companyId, String currency, long sellerId) {
        MapSqlParameterSource p = new MapSqlParameterSource("company", companyId).addValue("currency", currency)
                .addValue("seller", sellerId);
        String sql = "SELECT m.id, COALESCE(NULLIF(m.trade_name, ''), m.legal_name), m.city, m.description, m.website, m.approved_at,"
                + " (SELECT COUNT(*) FROM products p WHERE " + VISIBLE_PRODUCT + " AND " + SELLER_PRODUCT + ") AS products"
                + " FROM mp_sellers m"
                + " WHERE m.id = :seller AND m.company_id = :company AND m.kind = 'EXTERNAL' AND m.status = 'APPROVED'";
        return jdbc.query(sql, p,
                (rs, i) -> new SellerRow(rs.getLong(1), rs.getString(2), blankToNull(rs.getString(3)), blankToNull(rs.getString(4)),
                        blankToNull(rs.getString(5)), rs.getObject(6, LocalDateTime.class), rs.getInt(7)))
                .stream().findFirst();
    }

    @Override
    public Map<Long, ReputationRow> reputations(long companyId, Collection<Long> sellerIds, LocalDateTime since) {
        Map<Long, ReputationRow> result = new LinkedHashMap<>();
        if (sellerIds.isEmpty()) {
            return result;
        }
        MapSqlParameterSource p = new MapSqlParameterSource("company", companyId).addValue("ids", sellerIds)
                .addValue("since", since);
        // Cancelado "pagado": la orden llegó a PAID antes de cancelarse (si nunca se pagó no cuenta contra el vendedor).
        // shipped_at se guarda en UTC y ship_by es un día de Bogotá (UTC-5): a tiempo = antes de que termine ese día,
        // o sea antes de ship_by + 29 h en UTC.
        Map<Long, Long> claims = new LinkedHashMap<>();
        jdbc.query("""
                SELECT d.seller_id, COUNT(*) FROM mp_disputes d
                 WHERE d.company_id = :company AND d.seller_id IN (:ids) AND d.status = 'RESOLVED_BUYER' AND d.created_at >= :since
                 GROUP BY d.seller_id""", p, rs -> {
            claims.put(rs.getLong(1), rs.getLong(2));
        });
        jdbc.query("""
                SELECT o.seller_id,
                       SUM(CASE WHEN o.state = 'DELIVERED' THEN 1 ELSE 0 END),
                       SUM(CASE WHEN o.state = 'CANCELLED' AND EXISTS (SELECT 1 FROM order_events e
                                 WHERE e.order_id = o.id_order AND e.to_state = 'PAID') THEN 1 ELSE 0 END),
                       SUM(CASE WHEN o.shipped_at IS NOT NULL AND o.ship_by IS NOT NULL THEN 1 ELSE 0 END),
                       SUM(CASE WHEN o.shipped_at IS NOT NULL AND o.ship_by IS NOT NULL
                                 AND o.shipped_at < TIMESTAMPADD(HOUR, 29, o.ship_by) THEN 1 ELSE 0 END)
                  FROM orders o JOIN mp_sellers m ON m.id = o.seller_id
                 WHERE o.seller_id IN (:ids) AND m.company_id = :company AND m.kind = 'EXTERNAL' AND o.deleted = 0
                   AND o.created_at >= :since
                 GROUP BY o.seller_id""", p, rs -> {
            long seller = rs.getLong(1);
            result.put(seller, new ReputationRow(seller, rs.getLong(2), rs.getLong(3), rs.getLong(4), rs.getLong(5),
                    claims.getOrDefault(seller, 0L)));
        });
        return result;
    }

    @Override
    public List<PaymentOption> gateways() {
        return jdbc.query("""
                SELECT id_payment_type, name, provider FROM payment_types
                 WHERE deleted = 0 AND active = 1 AND kind = 'GATEWAY' AND provider IS NOT NULL ORDER BY position, id_payment_type""",
                new MapSqlParameterSource(), (rs, i) -> new PaymentOption(rs.getLong(1), rs.getString(2), rs.getString(3)));
    }

    @Override
    public List<LineRow> orderLines(Collection<Long> orderIds) {
        if (orderIds.isEmpty()) {
            return List.of();
        }
        return jdbc.query("""
                SELECT po.order_id, po.product_name, po.sku_code, po.quantity, po.unit_price, po.total, po.sku_id, po.offer_id,
                       p.slug
                  FROM product_orders po LEFT JOIN products p ON p.id_product = po.product_id
                 WHERE po.order_id IN (:ids) AND po.deleted = 0 ORDER BY po.order_id, po.id_product_order""",
                new MapSqlParameterSource("ids", orderIds),
                (rs, i) -> new LineRow(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getInt(4), rs.getBigDecimal(5),
                        rs.getBigDecimal(6), rs.getObject(7, Long.class), rs.getObject(8, Long.class), rs.getString(9)));
    }

    @Override
    public Map<Long, DeliveryRow> deliveries(Collection<Long> orderIds) {
        Map<Long, DeliveryRow> result = new LinkedHashMap<>();
        if (orderIds.isEmpty()) {
            return result;
        }
        jdbc.query("""
                SELECT o.id_order, o.delivery_method, o.tracking_number, c.name AS carrier_name, s.name AS store_name,
                       CONCAT_WS(', ', NULLIF(s.address, ''), NULLIF(s.city, '')) AS store_address, s.opening_hours
                  FROM orders o
                  LEFT JOIN carriers c ON c.id_carrier = o.carrier_id
                  LEFT JOIN stores s ON s.id_store = o.pickup_store_id
                 WHERE o.id_order IN (:ids)""",
                new MapSqlParameterSource("ids", orderIds),
                rs -> {
                    boolean pickup = "PICKUP".equals(rs.getString("delivery_method"));
                    result.put(rs.getLong("id_order"), new DeliveryRow(rs.getLong("id_order"), pickup,
                            pickup ? null : blankToNull(rs.getString("carrier_name")),
                            pickup ? null : blankToNull(rs.getString("tracking_number")),
                            pickup ? blankToNull(rs.getString("store_name")) : null,
                            pickup ? blankToNull(rs.getString("store_address")) : null,
                            pickup ? blankToNull(rs.getString("opening_hours")) : null));
                });
        return result;
    }

    @Override
    public Map<Long, List<StateRow>> timelines(Collection<Long> orderIds) {
        Map<Long, List<StateRow>> result = new LinkedHashMap<>();
        if (orderIds.isEmpty()) {
            return result;
        }
        // created_at se guarda en UTC (OrderEventLogAdapter).
        jdbc.query("SELECT order_id, to_state, MIN(created_at) AS reached_at FROM order_events"
                        + " WHERE order_id IN (:ids) AND to_state IS NOT NULL"
                        + " GROUP BY order_id, to_state ORDER BY order_id, reached_at",
                new MapSqlParameterSource("ids", orderIds),
                rs -> {
                    LocalDateTime at = rs.getObject("reached_at", LocalDateTime.class);
                    if (at != null) {
                        result.computeIfAbsent(rs.getLong("order_id"), k -> new ArrayList<>())
                                .add(new StateRow(rs.getLong("order_id"), rs.getString("to_state"), at.toInstant(ZoneOffset.UTC)));
                    }
                });
        return result;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }

    @Override
    public Map<Long, SkuRef> skuRefs(Collection<Long> skuIds) {
        Map<Long, SkuRef> result = new LinkedHashMap<>();
        if (skuIds.isEmpty()) {
            return result;
        }
        jdbc.query("""
                SELECT s.id_sku, s.product_id, p.category_id, s.price FROM product_skus s JOIN products p ON p.id_product = s.product_id
                 WHERE s.id_sku IN (:ids) AND s.deleted = 0 AND s.active = 1 AND p.deleted = 0 AND p.status = 'ACTIVE'""",
                new MapSqlParameterSource("ids", skuIds), rs -> {
                    long category = rs.getLong(3);
                    result.put(rs.getLong(1), new SkuRef(rs.getLong(1), rs.getLong(2), rs.wasNull() ? null : category,
                            rs.getBigDecimal(4)));
                });
        return result;
    }

    @Override
    public Map<Long, java.math.BigDecimal> ownPrices(Collection<Long> skuIds) {
        Map<Long, java.math.BigDecimal> result = new LinkedHashMap<>();
        if (skuIds.isEmpty()) {
            return result;
        }
        jdbc.query("""
                SELECT s.id_sku, s.price FROM product_skus s JOIN products p ON p.id_product = s.product_id
                 WHERE s.id_sku IN (:ids) AND s.deleted = 0 AND s.active = 1 AND p.deleted = 0 AND p.status = 'ACTIVE'""",
                new MapSqlParameterSource("ids", skuIds), rs -> {
                    result.put(rs.getLong(1), rs.getBigDecimal(2));
                });
        return result;
    }

    @Override
    public Map<Long, java.math.BigDecimal> offerPrices(long companyId, String currency, Collection<Long> offerIds) {
        Map<Long, java.math.BigDecimal> result = new LinkedHashMap<>();
        if (offerIds.isEmpty()) {
            return result;
        }
        jdbc.query("""
                SELECT id, price FROM mp_offers
                 WHERE id IN (:ids) AND company_id = :company AND currency = :currency AND status = 'ACTIVE'""",
                new MapSqlParameterSource("ids", offerIds).addValue("company", companyId).addValue("currency", currency), rs -> {
                    result.put(rs.getLong(1), rs.getBigDecimal(2));
                });
        return result;
    }

    @Override
    public Optional<String> openCheckout(Collection<Long> orderIds, Instant now) {
        if (orderIds.isEmpty()) {
            return Optional.empty();
        }
        return jdbc.queryForList("""
                SELECT checkout_url FROM payments
                 WHERE order_id IN (:ids) AND deleted = 0 AND status = 'PENDING' AND checkout_url IS NOT NULL
                   AND (expires_at IS NULL OR expires_at > :now)
                 ORDER BY id_payment DESC LIMIT 1""",
                new MapSqlParameterSource("ids", orderIds).addValue("now", utc(now)), String.class).stream().findFirst();
    }

    // ── Enlaces de seguimiento ─────────────────────────────────────────────

    @Override
    public void insert(long purchaseId, long companyId, String tokenHash, String email, Instant now) {
        jdbc.update("""
                INSERT INTO storefront_access (purchase_id, company_id, token_hash, email, created_at)
                VALUES (:purchase, :company, :hash, :email, :now)""",
                new MapSqlParameterSource("purchase", purchaseId).addValue("company", companyId).addValue("hash", tokenHash)
                        .addValue("email", email).addValue("now", utc(now)));
    }

    @Override
    public Optional<Access> find(String tokenHash) {
        return jdbc.query("SELECT purchase_id, company_id FROM storefront_access WHERE token_hash = :hash",
                new MapSqlParameterSource("hash", tokenHash), (rs, i) -> new Access(rs.getLong(1), rs.getLong(2))).stream().findFirst();
    }

    private static LocalDateTime utc(Instant instant) {
        return LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
    }
}
