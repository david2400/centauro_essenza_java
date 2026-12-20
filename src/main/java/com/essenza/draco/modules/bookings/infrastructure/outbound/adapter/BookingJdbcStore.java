package com.essenza.draco.modules.bookings.infrastructure.outbound.adapter;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import com.essenza.draco.modules.bookings.application.output.repository.BookingStore;
import com.essenza.draco.modules.bookings.domain.model.SlotPlanner.Taken;

/** {@code service_bookings} con JDBC. Las fechas se guardan en UTC. */
@Repository
public class BookingJdbcStore implements BookingStore {

    private static final String ROW = """
            SELECT b.id, b.product_id, p.name AS product_name, b.order_id, o.order_number, o.state AS order_state, pu.purchase_number,
                   b.store_id, st.name AS store_name, st.address AS store_address, st.city AS store_city, b.starts_at, b.ends_at,
                   b.status, b.customer_name, b.notes, b.created_at
              FROM service_bookings b
              JOIN orders o ON o.id_order = b.order_id
              LEFT JOIN products p ON p.id_product = b.product_id
              LEFT JOIN purchases pu ON pu.id_purchase = b.purchase_id
              LEFT JOIN stores st ON st.id_store = b.store_id""";

    private final NamedParameterJdbcTemplate jdbc;

    public BookingJdbcStore(NamedParameterJdbcTemplate marketplaceJdbc) {
        this.jdbc = marketplaceJdbc;
    }

    @Override
    public List<Taken> taken(long productId, Instant from, Instant to, Instant heldSince, Long except) {
        MapSqlParameterSource p = new MapSqlParameterSource("product", productId).addValue("from", utc(from)).addValue("to", utc(to))
                .addValue("held", utc(heldSince));
        String exclude = "";
        if (except != null) {
            p.addValue("except", except);
            exclude = " AND b.id <> :except";
        }
        return jdbc.query("""
                SELECT b.starts_at, b.ends_at FROM service_bookings b JOIN orders o ON o.id_order = b.order_id
                 WHERE b.product_id = :product AND b.starts_at < :to AND b.ends_at > :from AND o.state <> 'CANCELLED'
                   AND (b.status IN ('CONFIRMED', 'ATTENDED', 'NO_SHOW') OR (b.status = 'PENDING_PAYMENT' AND b.created_at > :held))"""
                + exclude, p, (rs, i) -> new Taken(instant(rs, "starts_at"), instant(rs, "ends_at")));
    }

    @Override
    public long insert(NewBooking b) {
        GeneratedKeyHolder keys = new GeneratedKeyHolder();
        jdbc.update("""
                INSERT INTO service_bookings (company_id, product_id, sku_id, order_id, purchase_id, store_id, starts_at, ends_at, status,
                                              customer_name, notes, created_at, updated_at)
                VALUES (:company, :product, :sku, :order, :purchase, :store, :start, :end, 'PENDING_PAYMENT', :customer, :notes, :at, :at)""",
                new MapSqlParameterSource("company", b.companyId()).addValue("product", b.productId()).addValue("sku", b.skuId())
                        .addValue("order", b.orderId()).addValue("purchase", b.purchaseId()).addValue("store", b.storeId())
                        .addValue("start", utc(b.start())).addValue("end", utc(b.end())).addValue("customer", b.customerName())
                        .addValue("notes", b.notes()).addValue("at", utc(b.at())), keys, new String[] {"id"});
        return keys.getKey().longValue();
    }

    @Override
    public int confirmOrder(long orderId, Instant at) {
        return jdbc.update("""
                UPDATE service_bookings SET status = 'CONFIRMED', updated_at = :at, updated_by = 'pago'
                 WHERE order_id = :order AND status = 'PENDING_PAYMENT'""",
                new MapSqlParameterSource("order", orderId).addValue("at", utc(at)));
    }

    @Override
    public List<BookingRow> byPurchase(long purchaseId) {
        return jdbc.query(ROW + " WHERE b.purchase_id = :purchase ORDER BY b.starts_at",
                new MapSqlParameterSource("purchase", purchaseId), (rs, i) -> row(rs));
    }

    @Override
    public List<BookingRow> agenda(long companyId, Instant from, Instant to, Long productId) {
        MapSqlParameterSource p = new MapSqlParameterSource("company", companyId).addValue("from", utc(from)).addValue("to", utc(to));
        String filter = "";
        if (productId != null) {
            p.addValue("product", productId);
            filter = " AND b.product_id = :product";
        }
        return jdbc.query(ROW + " WHERE b.company_id = :company AND b.starts_at < :to AND b.ends_at > :from" + filter
                + " ORDER BY b.starts_at, b.id LIMIT 2000", p, (rs, i) -> row(rs));
    }

    @Override
    public Optional<BookingRow> lock(long companyId, long bookingId) {
        List<Long> ids = jdbc.queryForList("SELECT id FROM service_bookings WHERE id = :id AND company_id = :company FOR UPDATE",
                new MapSqlParameterSource("id", bookingId).addValue("company", companyId), Long.class);
        if (ids.isEmpty()) {
            return Optional.empty();
        }
        return jdbc.query(ROW + " WHERE b.id = :id", new MapSqlParameterSource("id", bookingId), (rs, i) -> row(rs)).stream().findFirst();
    }

    @Override
    public void setStatus(long bookingId, String status, String actor, Instant at) {
        jdbc.update("UPDATE service_bookings SET status = :status, updated_at = :at, updated_by = :actor WHERE id = :id",
                new MapSqlParameterSource("id", bookingId).addValue("status", status).addValue("at", utc(at)).addValue("actor", actor));
    }

    @Override
    public void reschedule(long bookingId, Instant start, Instant end, String actor, Instant at) {
        jdbc.update("""
                UPDATE service_bookings SET starts_at = :start, ends_at = :end, reminded_at = NULL, updated_at = :at, updated_by = :actor
                 WHERE id = :id""",
                new MapSqlParameterSource("id", bookingId).addValue("start", utc(start)).addValue("end", utc(end)).addValue("at", utc(at))
                        .addValue("actor", actor));
    }

    @Override
    public List<BookingRow> dueReminders(Instant from, Instant to, int limit) {
        return jdbc.query(ROW + " " + """
                 WHERE b.status = 'CONFIRMED' AND b.reminded_at IS NULL AND b.starts_at > :from AND b.starts_at <= :to
                   AND o.state <> 'CANCELLED' ORDER BY b.starts_at LIMIT :limit""",
                new MapSqlParameterSource("from", utc(from)).addValue("to", utc(to)).addValue("limit", limit), (rs, i) -> row(rs));
    }

    @Override
    public void markReminded(long bookingId, Instant at) {
        jdbc.update("UPDATE service_bookings SET reminded_at = :at WHERE id = :id",
                new MapSqlParameterSource("id", bookingId).addValue("at", utc(at)));
    }

    private static BookingRow row(ResultSet rs) throws SQLException {
        long store = rs.getLong("store_id");
        Long storeId = rs.wasNull() ? null : store;
        return new BookingRow(rs.getLong("id"), rs.getLong("product_id"), rs.getString("product_name"), rs.getLong("order_id"),
                rs.getString("order_number"), rs.getString("order_state"), rs.getString("purchase_number"), storeId,
                rs.getString("store_name"), rs.getString("store_address"), rs.getString("store_city"), instant(rs, "starts_at"),
                instant(rs, "ends_at"), rs.getString("status"), rs.getString("customer_name"), rs.getString("notes"),
                instant(rs, "created_at"));
    }

    private static Instant instant(ResultSet rs, String column) throws SQLException {
        LocalDateTime value = rs.getObject(column, LocalDateTime.class);
        return value == null ? null : value.toInstant(ZoneOffset.UTC);
    }

    private static LocalDateTime utc(Instant at) {
        return LocalDateTime.ofInstant(at, ZoneOffset.UTC);
    }
}
