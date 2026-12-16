package com.essenza.draco.modules.sales.infrastructure.outbound.repositories.storefront;

import static com.essenza.draco.modules.sales.infrastructure.outbound.repositories.storefront.StorefrontJdbcAdapter.COMPARE_PRICE;
import static com.essenza.draco.modules.sales.infrastructure.outbound.repositories.storefront.StorefrontJdbcAdapter.DEAL;
import static com.essenza.draco.modules.sales.infrastructure.outbound.repositories.storefront.StorefrontJdbcAdapter.DISCOUNT;
import static com.essenza.draco.modules.sales.infrastructure.outbound.repositories.storefront.StorefrontJdbcAdapter.FROM_PRICE;
import static com.essenza.draco.modules.sales.infrastructure.outbound.repositories.storefront.StorefrontJdbcAdapter.MAX_FACET_OPTIONS;
import static com.essenza.draco.modules.sales.infrastructure.outbound.repositories.storefront.StorefrontJdbcAdapter.RATING;
import static com.essenza.draco.modules.sales.infrastructure.outbound.repositories.storefront.StorefrontJdbcAdapter.VISIBLE_PRODUCT;
import static com.essenza.draco.modules.sales.infrastructure.outbound.repositories.storefront.StorefrontJdbcAdapter.conditionExists;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore.BrandRow;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore.CategoryRow;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore.Facet;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore.FacetCount;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore.Facets;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore.PriceRange;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore.ProductPage;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore.SearchFilter;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontSearchIndex;
import com.essenza.draco.modules.sales.domain.model.storefront.PriceRanges;
import com.essenza.draco.modules.sales.domain.model.storefront.SearchText;

/**
 * Índice de lectura del catálogo público ({@code storefront_product_search}).
 *
 * <p><b>Escritura.</b> {@link #rebuild} materializa, por tramos de ids, lo que el catálogo calcula en vivo (las mismas
 * expresiones de {@link StorefrontJdbcAdapter}: visible, "desde", precio antes, descuento, calificación y condiciones)
 * y borra las filas de productos que dejaron de venderse. Es idempotente y no bloquea la búsqueda: mientras corre se
 * sigue leyendo la versión anterior de cada fila.
 *
 * <p><b>Lectura.</b> La búsqueda y los conteos de filtros leen solo esta tabla, con índices: texto con FULLTEXT ngram
 * (palabras parciales, sin tildes) y orden por relevancia. Hasta que la primera reconstrucción de esta instancia termina
 * (o si se apaga con {@code essenza.storefront.search-index.enabled=false}) el adaptador usa las consultas en vivo.
 *
 * <p>El índice puede ir unos minutos atrás del stock y los precios (intervalo del job): la ficha, el carrito y el pago
 * siempre leen y validan en vivo.
 */
@Repository
public class StorefrontSearchIndexJdbc implements StorefrontSearchIndex {

    private static final Logger log = LoggerFactory.getLogger(StorefrontSearchIndexJdbc.class);
    /** Productos por sentencia de reconstrucción: transacciones cortas, sin bloquear la tabla mucho tiempo. */
    static final int BATCH = 2000;
    static final Map<String, String> CONDITION_COLUMNS = Map.of("NEW", "s.has_new", "USED", "s.has_used",
            "REFURBISHED", "s.has_refurbished");

    private final NamedParameterJdbcTemplate jdbc;
    private final boolean enabled;
    private final Clock clock;
    /** Empresa y moneda ya reconstruidas por esta instancia: solo entonces se lee del índice. */
    private final Set<String> ready = ConcurrentHashMap.newKeySet();
    /**
     * ¿Existe el FULLTEXT de search_text? Se revisa en cada reconstrucción: en producción (ddl-auto=validate)
     * SchemaFinisher solo lo informa, y hasta que se cree a mano el texto se busca con LIKE sobre el índice.
     */
    private volatile boolean fullTextIndex;

    @Autowired
    public StorefrontSearchIndexJdbc(NamedParameterJdbcTemplate marketplaceJdbc,
            @Value("${essenza.storefront.search-index.enabled:true}") boolean enabled) {
        this(marketplaceJdbc, enabled, Clock.systemUTC());
    }

    StorefrontSearchIndexJdbc(NamedParameterJdbcTemplate jdbc, boolean enabled, Clock clock) {
        this.jdbc = jdbc;
        this.enabled = enabled;
        this.clock = clock;
    }

    private static String key(long companyId, String currency) {
        return companyId + "|" + currency;
    }

    /**
     * ¿Esta búsqueda se puede responder desde el índice? Los filtros por vendedor y por opciones de atributos siguen en
     * vivo (el índice no los guarda).
     */
    boolean serves(long companyId, String currency, SearchFilter filter) {
        return filter.sellerId() == null && !filter.hasAttributes() && ready(companyId, currency);
    }

    /** ¿El índice de la empresa y moneda ya se construyó en esta instancia? */
    boolean ready(long companyId, String currency) {
        return enabled && ready.contains(key(companyId, currency));
    }

    /** Categorías con productos a la venta (desde el índice: sin recalcular stock ni ofertas). */
    List<CategoryRow> categories(long companyId, String currency) {
        return jdbc.query("""
                SELECT c.id_category, c.name, c.slug, COUNT(*) AS products
                  FROM storefront_product_search s JOIN categories c ON c.id_category = s.category_id AND c.deleted = 0
                 WHERE s.company_id = :company AND s.currency = :currency
                 GROUP BY c.id_category, c.name, c.slug ORDER BY c.name""", params(companyId, currency),
                (rs, i) -> new CategoryRow(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getInt(4)));
    }

    /** Marcas con productos a la venta (desde el índice). */
    List<BrandRow> brands(long companyId, String currency) {
        return jdbc.query("""
                SELECT b.id_brand, b.name, COUNT(*) AS products, b.slug
                  FROM storefront_product_search s JOIN brands b ON b.id_brand = s.brand_id
                 WHERE s.company_id = :company AND s.currency = :currency
                 GROUP BY b.id_brand, b.name, b.slug ORDER BY b.name""", params(companyId, currency),
                (rs, i) -> new BrandRow(rs.getLong(1), rs.getString(2), rs.getInt(3), rs.getString(4)));
    }

    @Override
    public boolean enabled() {
        return enabled;
    }

    // ---------------------------------------------------------------- reconstrucción

    static final String UPSERT = """
            INSERT INTO storefront_product_search (company_id, currency, product_id, category_id, brand_id, name, search_text,
                   from_price, compare_price, discount, deal, rating_avg, has_new, has_used, has_refurbished, indexed_at)
            SELECT :company, :currency, p.id_product, p.category_id, p.brand_id, LEFT(p.name, 255),
                   LEFT(CONCAT_WS(' ', p.name, b.name, c.name,
                        (SELECT GROUP_CONCAT(CONCAT_WS(' ', x.code, x.name) SEPARATOR ' ') FROM product_skus x
                          WHERE x.product_id = p.id_product AND x.deleted = 0),
                        LEFT(p.description, 1500)), 6000),
                   %s, %s, %s, CASE WHEN %s THEN 1 ELSE 0 END, %s,
                   CASE WHEN %s THEN 1 ELSE 0 END, CASE WHEN %s THEN 1 ELSE 0 END, CASE WHEN %s THEN 1 ELSE 0 END, :now
              FROM products p
              LEFT JOIN brands b ON b.id_brand = p.brand_id
              LEFT JOIN categories c ON c.id_category = p.category_id AND c.deleted = 0
             WHERE %s AND p.id_product BETWEEN :from AND :to
            ON DUPLICATE KEY UPDATE category_id = VALUES(category_id), brand_id = VALUES(brand_id), name = VALUES(name),
                   search_text = VALUES(search_text), from_price = VALUES(from_price), compare_price = VALUES(compare_price),
                   discount = VALUES(discount), deal = VALUES(deal), rating_avg = VALUES(rating_avg), has_new = VALUES(has_new),
                   has_used = VALUES(has_used), has_refurbished = VALUES(has_refurbished), indexed_at = VALUES(indexed_at)"""
            .formatted(FROM_PRICE, COMPARE_PRICE, "GREATEST(-1, LEAST(1, " + DISCOUNT + "))", DEAL, RATING, conditionExists("cNew"), conditionExists("cUsed"),
                    conditionExists("cRefurbished"), VISIBLE_PRODUCT);

    @Override
    public int rebuild(long companyId, String currency) {
        if (!enabled) {
            return 0;
        }
        long started = System.nanoTime();
        Timestamp now = Timestamp.valueOf(LocalDateTime.now(clock.withZone(ZoneOffset.UTC)));
        Map<String, Object> range = jdbc.queryForMap("SELECT MIN(id_product) AS lo, MAX(id_product) AS hi FROM products WHERE deleted = 0",
                new MapSqlParameterSource());
        int written = 0;
        if (range.get("lo") != null) {
            long lo = ((Number) range.get("lo")).longValue();
            long hi = ((Number) range.get("hi")).longValue();
            for (long from = lo; from <= hi; from += BATCH) {
                MapSqlParameterSource p = new MapSqlParameterSource("company", companyId).addValue("currency", currency)
                        .addValue("now", now).addValue("from", from).addValue("to", from + BATCH - 1)
                        .addValue("cNew", "NEW").addValue("cUsed", "USED").addValue("cRefurbished", "REFURBISHED");
                written += jdbc.update(UPSERT, p);
            }
        }
        int removed = jdbc.update("DELETE FROM storefront_product_search WHERE company_id = :company AND currency = :currency"
                + " AND indexed_at < :now", new MapSqlParameterSource("company", companyId).addValue("currency", currency)
                .addValue("now", now));
        Integer ft = jdbc.queryForObject("SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE()"
                + " AND TABLE_NAME = 'storefront_product_search' AND INDEX_TYPE = 'FULLTEXT'", new MapSqlParameterSource(), Integer.class);
        boolean hadFullText = fullTextIndex;
        fullTextIndex = ft != null && ft > 0;
        if (!fullTextIndex && (hadFullText || !ready.contains(key(companyId, currency)))) {
            log.warn("storefront_product_search no tiene índice FULLTEXT: el texto se busca con LIKE (más lento). Créalo con "
                    + "SET SESSION innodb_ft_enable_stopword = OFF; ALTER TABLE storefront_product_search ADD FULLTEXT INDEX "
                    + "ft_sps_search_text (search_text) WITH PARSER ngram;");
        }
        ready.add(key(companyId, currency));
        long ms = (System.nanoTime() - started) / 1_000_000;
        // ON DUPLICATE KEY cuenta 2 por fila actualizada: el número es orientativo.
        log.info("Índice del catálogo {} {}: {} fila(s) escritas, {} retirada(s) en {} ms", companyId, currency, written, removed, ms);
        return written;
    }

    // ---------------------------------------------------------------- lectura

    /** WHERE sobre el índice (alias {@code s}) con sus parámetros. */
    StringBuilder where(SearchFilter filter, MapSqlParameterSource p) {
        return where(filter, p, fullTextIndex);
    }

    /** {@code withFullText}: false = el texto se busca con LIKE (no hay índice FULLTEXT). */
    static StringBuilder where(SearchFilter filter, MapSqlParameterSource p, boolean withFullText) {
        StringBuilder where = new StringBuilder(" WHERE s.company_id = :company AND s.currency = :currency");
        String ft = withFullText ? fullText(filter) : null;
        if (ft != null) {
            where.append(" AND MATCH(s.search_text) AGAINST(:ft IN BOOLEAN MODE)");
            p.addValue("ft", ft);
        } else if (filter.like() != null) {
            // Sin FULLTEXT, o solo palabras de una letra (no hay token ngram que buscar).
            where.append(" AND s.search_text LIKE :like");
            p.addValue("like", filter.like());
        }
        if (filter.categoryId() != null) {
            where.append(" AND s.category_id = :category");
            p.addValue("category", filter.categoryId());
        }
        List<Long> brands = filter.brands();
        if (!brands.isEmpty()) {
            where.append(" AND s.brand_id IN (:brands)");
            p.addValue("brands", brands);
        }
        if (filter.minPrice() != null) {
            where.append(" AND s.from_price >= :minPrice");
            p.addValue("minPrice", filter.minPrice());
        }
        if (filter.maxPrice() != null) {
            where.append(" AND s.from_price <= :maxPrice");
            p.addValue("maxPrice", filter.maxPrice());
        }
        if (filter.deals()) {
            where.append(" AND s.deal = 1");
        }
        if (filter.condition() != null) {
            where.append(" AND ").append(conditionColumn(filter.condition())).append(" = 1");
        }
        if (filter.minRating() != null) {
            where.append(" AND s.rating_avg >= :minRating");
            p.addValue("minRating", filter.minRating());
        }
        return where;
    }

    static String fullText(SearchFilter filter) {
        return filter.like() == null ? null : SearchText.booleanQuery(filter.text());
    }

    /** Columna de la condición; solo las conocidas (el servicio ya validó, nada del usuario llega al SQL). */
    static String conditionColumn(String condition) {
        String column = CONDITION_COLUMNS.get(condition);
        if (column == null) {
            throw new IllegalArgumentException("Condición no válida: " + condition);
        }
        return column;
    }

    static String orderBy(String sort, boolean hasText) {
        return switch (sort == null ? "NEWEST" : sort) {
            case "NAME" -> " ORDER BY s.name, s.product_id";
            case "PRICE_ASC" -> " ORDER BY s.from_price, s.product_id DESC";
            case "PRICE_DESC" -> " ORDER BY s.from_price DESC, s.product_id DESC";
            case "DISCOUNT" -> " ORDER BY s.discount DESC, s.product_id DESC";
            case "RELEVANCE" -> hasText
                    ? " ORDER BY MATCH(s.search_text) AGAINST(:ft IN BOOLEAN MODE) DESC, s.product_id DESC"
                    : " ORDER BY s.product_id DESC";
            default -> " ORDER BY s.product_id DESC";
        };
    }

    ProductPage search(long companyId, String currency, SearchFilter filter, String sort, int offset, int limit) {
        MapSqlParameterSource p = new MapSqlParameterSource("company", companyId).addValue("currency", currency);
        StringBuilder where = where(filter, p);
        Long total = jdbc.queryForObject("SELECT COUNT(*) FROM storefront_product_search s" + where, p, Long.class);
        if (total == null || total == 0 || offset >= total) {
            return new ProductPage(List.of(), total == null ? 0 : total);
        }
        p.addValue("limit", limit).addValue("offset", offset);
        List<Long> ids = jdbc.queryForList("SELECT s.product_id FROM storefront_product_search s" + where
                + orderBy(sort, p.hasValue("ft")) + " LIMIT :limit OFFSET :offset", p, Long.class);
        return new ProductPage(ids, total);
    }

    /**
     * Conteos en 3 consultas: categorías, marcas, y ofertas + condiciones + calificaciones juntas. En la última cada
     * columna aplica los filtros de las otras dos dimensiones y no el suyo (el mismo resultado que contarlas por separado).
     */
    Facets facets(long companyId, String currency, SearchFilter filter) {
        MapSqlParameterSource pc = params(companyId, currency);
        List<FacetCount> categories = jdbc.query("SELECT c.id_category, c.name, COUNT(*) FROM storefront_product_search s"
                        + " JOIN categories c ON c.id_category = s.category_id AND c.deleted = 0" + where(filter.without(Facet.CATEGORY), pc)
                        + " GROUP BY c.id_category, c.name ORDER BY COUNT(*) DESC, c.name LIMIT " + MAX_FACET_OPTIONS, pc,
                (rs, i) -> new FacetCount(rs.getLong(1), rs.getString(2), rs.getLong(3)));

        MapSqlParameterSource pb = params(companyId, currency);
        List<FacetCount> brands = jdbc.query("SELECT b.id_brand, b.name, COUNT(*) FROM storefront_product_search s"
                        + " JOIN brands b ON b.id_brand = s.brand_id" + where(filter.without(Facet.BRAND), pb)
                        + " GROUP BY b.id_brand, b.name ORDER BY COUNT(*) DESC, b.name LIMIT " + MAX_FACET_OPTIONS, pb,
                (rs, i) -> new FacetCount(rs.getLong(1), rs.getString(2), rs.getLong(3)));

        MapSqlParameterSource pk = params(companyId, currency);
        SearchFilter base = filter.without(Facet.DEALS).without(Facet.CONDITION).without(Facet.RATING);
        StringBuilder baseWhere = where(base, pk);
        String dealOk = filter.deals() ? "s.deal = 1" : "1 = 1";
        String conditionOk = filter.condition() != null ? conditionColumn(filter.condition()) + " = 1" : "1 = 1";
        String ratingOk = "1 = 1";
        if (filter.minRating() != null) {
            ratingOk = "s.rating_avg >= :minRatingOk";
            pk.addValue("minRatingOk", filter.minRating());
        }
        String sql = "SELECT " + sum("s.deal = 1", conditionOk, ratingOk) + ", "
                + sum("s.has_new = 1", dealOk, ratingOk) + ", " + sum("s.has_used = 1", dealOk, ratingOk) + ", "
                + sum("s.has_refurbished = 1", dealOk, ratingOk) + ", "
                + sum("s.rating_avg >= 4", dealOk, conditionOk) + ", " + sum("s.rating_avg >= 3", dealOk, conditionOk)
                + " FROM storefront_product_search s" + baseWhere;
        long[] n = new long[6];
        jdbc.query(sql, pk, rs -> {
            for (int i = 0; i < n.length; i++) {
                n[i] = rs.getLong(i + 1);
            }
        });
        Map<String, Long> conditions = new LinkedHashMap<>();
        conditions.put("NEW", n[1]);
        conditions.put("USED", n[2]);
        conditions.put("REFURBISHED", n[3]);
        return new Facets(categories, brands, n[0], conditions, n[4], n[5], prices(companyId, currency, filter));
    }

    /**
     * Rangos de precio sugeridos dentro de la búsqueda sin su propio filtro de precio: primero el menor y el mayor precio,
     * luego cuántos productos caen en cada rango. Los extremos son inclusivos, igual que el filtro (el conteo de cada
     * opción es lo que se ve al elegirla). Se omiten los rangos vacíos.
     */
    List<PriceRange> prices(long companyId, String currency, SearchFilter filter) {
        SearchFilter base = filter.without(Facet.PRICE);
        MapSqlParameterSource pm = params(companyId, currency);
        BigDecimal[] bounds = new BigDecimal[2];
        jdbc.query("SELECT MIN(s.from_price), MAX(s.from_price) FROM storefront_product_search s" + where(base, pm), pm, rs -> {
            bounds[0] = rs.getBigDecimal(1);
            bounds[1] = rs.getBigDecimal(2);
        });
        List<BigDecimal> cuts = PriceRanges.cuts(bounds[0], bounds[1]);
        if (cuts.isEmpty()) {
            return List.of();
        }
        MapSqlParameterSource pr = params(companyId, currency);
        List<String> sums = new ArrayList<>();
        List<BigDecimal[]> ranges = new ArrayList<>();
        for (int i = 0; i <= cuts.size(); i++) {
            BigDecimal lo = i == 0 ? null : cuts.get(i - 1);
            BigDecimal hi = i == cuts.size() ? null : cuts.get(i);
            List<String> conditions = new ArrayList<>();
            if (lo != null) {
                conditions.add("s.from_price >= :lo" + i);
                pr.addValue("lo" + i, lo);
            }
            if (hi != null) {
                conditions.add("s.from_price <= :hi" + i);
                pr.addValue("hi" + i, hi);
            }
            sums.add("COALESCE(SUM(CASE WHEN " + String.join(" AND ", conditions) + " THEN 1 ELSE 0 END), 0)");
            ranges.add(new BigDecimal[] {lo, hi});
        }
        long[] counts = new long[ranges.size()];
        jdbc.query("SELECT " + String.join(", ", sums) + " FROM storefront_product_search s" + where(base, pr), pr, rs -> {
            for (int i = 0; i < counts.length; i++) {
                counts[i] = rs.getLong(i + 1);
            }
        });
        List<PriceRange> out = new ArrayList<>();
        for (int i = 0; i < counts.length; i++) {
            if (counts[i] > 0) {
                out.add(new PriceRange(ranges.get(i)[0], ranges.get(i)[1], counts[i]));
            }
        }
        return List.copyOf(out);
    }

    private static String sum(String what, String... others) {
        return "COALESCE(SUM(CASE WHEN " + what + " AND " + String.join(" AND ", others) + " THEN 1 ELSE 0 END), 0)";
    }

    private static MapSqlParameterSource params(long companyId, String currency) {
        return new MapSqlParameterSource("company", companyId).addValue("currency", currency);
    }
}
