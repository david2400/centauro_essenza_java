package com.essenza.draco.modules.bookings.infrastructure.outbound.adapter;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.essenza.draco.modules.bookings.application.output.repository.ServiceCatalogStore;
import com.essenza.draco.modules.bookings.domain.model.ServiceSetup;
import com.essenza.draco.shared.common.bookings.ServiceProducts;

/** Agenda de los servicios con JDBC; también le dice al inventario y a la tienda qué productos son servicios. */
@Repository
public class ServiceCatalogJdbcStore implements ServiceCatalogStore, ServiceProducts {

    private static final String SETUP = """
            SELECT product_id, duration_minutes, buffer_minutes, capacity, lead_minutes, horizon_days, store_id, active
              FROM service_offerings WHERE product_id = :product""";

    private static final String FIRST_SKU = """
            (SELECT s.%s FROM product_skus s WHERE s.product_id = p.id_product AND s.deleted = 0 AND s.active = 1
              ORDER BY s.id_sku LIMIT 1)""";

    private static final String PRODUCT = "SELECT p.id_product, p.name, p.slug, p.image_url, " + FIRST_SKU.formatted("id_sku")
            + " AS sku_id, " + FIRST_SKU.formatted("price") + " AS price FROM products p WHERE p.deleted = 0";

    private record Head(int duration, int buffer, int capacity, int lead, int horizon, long store, boolean active) {
    }

    private final NamedParameterJdbcTemplate jdbc;

    public ServiceCatalogJdbcStore(NamedParameterJdbcTemplate marketplaceJdbc) {
        this.jdbc = marketplaceJdbc;
    }

    @Override
    public Optional<ServiceSetup> setup(long productId) {
        return read(SETUP, productId);
    }

    @Override
    public Optional<ServiceSetup> lockSetup(long productId) {
        return read(SETUP + " FOR UPDATE", productId);
    }

    private Optional<ServiceSetup> read(String sql, long productId) {
        MapSqlParameterSource p = new MapSqlParameterSource("product", productId);
        List<Head> head = jdbc.query(sql, p, (rs, i) -> new Head(rs.getInt("duration_minutes"), rs.getInt("buffer_minutes"),
                rs.getInt("capacity"), rs.getInt("lead_minutes"), rs.getInt("horizon_days"), rs.getLong("store_id"), rs.getBoolean("active")));
        if (head.isEmpty()) {
            return Optional.empty();
        }
        Head h = head.get(0);
        List<ServiceSetup.Window> weekly = jdbc.query(
                "SELECT weekday, start_time, end_time FROM service_windows WHERE product_id = :product ORDER BY weekday, start_time", p,
                (rs, i) -> new ServiceSetup.Window(DayOfWeek.of(rs.getInt("weekday")), rs.getObject("start_time", LocalTime.class),
                        rs.getObject("end_time", LocalTime.class)));
        List<LocalDate> blackouts = jdbc.query("SELECT day FROM service_blackouts WHERE product_id = :product ORDER BY day", p,
                (rs, i) -> rs.getObject("day", LocalDate.class));
        return Optional.of(new ServiceSetup(h.duration(), h.buffer(), h.capacity(), h.lead(), h.horizon(), h.store(), h.active(), weekly,
                new TreeSet<>(blackouts)));
    }

    @Override
    public void saveSetup(long productId, ServiceSetup s, String actor, Instant at) {
        MapSqlParameterSource p = new MapSqlParameterSource("product", productId).addValue("duration", s.durationMinutes())
                .addValue("buffer", s.bufferMinutes()).addValue("capacity", s.capacity()).addValue("lead", s.leadMinutes())
                .addValue("horizon", s.horizonDays()).addValue("store", s.storeId()).addValue("active", s.active())
                .addValue("at", LocalDateTime.ofInstant(at, ZoneOffset.UTC)).addValue("actor", actor);
        int updated = jdbc.update("""
                UPDATE service_offerings SET duration_minutes = :duration, buffer_minutes = :buffer, capacity = :capacity,
                       lead_minutes = :lead, horizon_days = :horizon, store_id = :store, active = :active, updated_at = :at,
                       updated_by = :actor WHERE product_id = :product""", p);
        if (updated == 0) {
            jdbc.update("""
                    INSERT INTO service_offerings (product_id, duration_minutes, buffer_minutes, capacity, lead_minutes, horizon_days,
                                                   store_id, active, updated_at, updated_by)
                    VALUES (:product, :duration, :buffer, :capacity, :lead, :horizon, :store, :active, :at, :actor)""", p);
        }
        jdbc.update("DELETE FROM service_windows WHERE product_id = :product", p);
        for (ServiceSetup.Window w : s.weekly()) {
            jdbc.update("INSERT INTO service_windows (product_id, weekday, start_time, end_time) VALUES (:product, :day, :start, :end)",
                    new MapSqlParameterSource("product", productId).addValue("day", w.day().getValue()).addValue("start", w.start())
                            .addValue("end", w.end()));
        }
        jdbc.update("DELETE FROM service_blackouts WHERE product_id = :product", p);
        for (LocalDate day : s.blackouts()) {
            jdbc.update("INSERT INTO service_blackouts (product_id, day) VALUES (:product, :day)",
                    new MapSqlParameterSource("product", productId).addValue("day", day));
        }
    }

    @Override
    public Optional<ServiceProduct> product(long productId) {
        return jdbc.query(PRODUCT + " AND p.id_product = :product", new MapSqlParameterSource("product", productId),
                (rs, i) -> product(rs)).stream().findFirst();
    }

    @Override
    public Optional<ServiceProduct> publishedProduct(String slugOrId) {
        if (slugOrId == null || slugOrId.isBlank() || slugOrId.length() > 200) {
            return Optional.empty();
        }
        String key = slugOrId.strip();
        long id = key.matches("\\d{1,18}") ? Long.parseLong(key) : -1L;
        return jdbc.query(PRODUCT + " AND p.status = 'ACTIVE' AND (p.slug = :slug OR p.id_product = :id)",
                new MapSqlParameterSource("slug", key).addValue("id", id), (rs, i) -> product(rs)).stream().findFirst();
    }

    @Override
    public Optional<Location> location(long storeId) {
        return jdbc.query("SELECT id_store, name, address, city FROM stores WHERE id_store = :store AND deleted = 0 AND active = 1",
                new MapSqlParameterSource("store", storeId),
                (rs, i) -> new Location(rs.getLong("id_store"), rs.getString("name"), rs.getString("address"), rs.getString("city")))
                .stream().findFirst();
    }

    @Override
    public boolean isService(long productId) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM service_offerings WHERE product_id = :product",
                new MapSqlParameterSource("product", productId), Integer.class);
        return n != null && n > 0;
    }

    @Override
    public Set<Long> serviceSkus(Collection<Long> skuIds) {
        if (skuIds == null || skuIds.isEmpty()) {
            return Set.of();
        }
        return new HashSet<>(jdbc.queryForList("""
                SELECT s.id_sku FROM product_skus s JOIN service_offerings o ON o.product_id = s.product_id WHERE s.id_sku IN (:skus)""",
                new MapSqlParameterSource("skus", skuIds), Long.class));
    }

    private static ServiceProduct product(ResultSet rs) throws SQLException {
        long sku = rs.getLong("sku_id");
        Long skuId = rs.wasNull() ? null : sku;
        return new ServiceProduct(rs.getLong("id_product"), skuId, rs.getString("name"), rs.getString("slug"), rs.getBigDecimal("price"),
                rs.getString("image_url"));
    }
}
