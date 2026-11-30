package com.essenza.draco.modules.sales.infrastructure.outbound.repositories.storefront;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import com.essenza.draco.modules.sales.application.output.storefront.StorefrontSupportStore;

/** {@code order_messages} con JDBC. Las fechas se guardan en UTC. */
@Repository
public class StorefrontSupportJdbcStore implements StorefrontSupportStore {

    private static final String SUB_ORDER = """
            SELECT o.id_order, o.order_number, o.state, s.kind
              FROM orders o LEFT JOIN mp_sellers s ON s.id = o.seller_id""";

    private static final String SELECT_THREAD = """
            SELECT o.id_order, o.order_number, p.purchase_number, COALESCE(s.trade_name, s.legal_name) AS seller_name,
                   o.customer_name, m.author, m.body, m.created_at, t.n
            """;

    /** Último mensaje y total de mensajes por orden. */
    private static final String THREADS = """
            FROM (SELECT order_id, MAX(id) AS last_id, COUNT(*) AS n FROM order_messages WHERE company_id = :company GROUP BY order_id) t
              JOIN order_messages m ON m.id = t.last_id
              JOIN orders o ON o.id_order = t.order_id
              LEFT JOIN purchases p ON p.id_purchase = o.purchase_id
              LEFT JOIN mp_sellers s ON s.id = o.seller_id""";

    private final NamedParameterJdbcTemplate jdbc;

    public StorefrontSupportJdbcStore(NamedParameterJdbcTemplate marketplaceJdbc) {
        this.jdbc = marketplaceJdbc;
    }

    @Override
    public List<SubOrderRef> subOrders(long purchaseId) {
        return jdbc.query(SUB_ORDER + " WHERE o.purchase_id = :purchase ORDER BY o.id_order",
                new MapSqlParameterSource("purchase", purchaseId), (rs, i) -> subOrder(rs));
    }

    @Override
    public Optional<SubOrderRef> subOrder(long companyId, long orderId) {
        return jdbc.query(SUB_ORDER + " JOIN purchases p ON p.id_purchase = o.purchase_id WHERE o.id_order = :order AND p.company_id = :company",
                new MapSqlParameterSource("order", orderId).addValue("company", companyId), (rs, i) -> subOrder(rs)).stream().findFirst();
    }

    @Override
    public long addMessage(long companyId, long orderId, String author, String authorName, String body, Instant at) {
        GeneratedKeyHolder keys = new GeneratedKeyHolder();
        jdbc.update("""
                INSERT INTO order_messages (company_id, order_id, author, author_name, body, created_at)
                VALUES (:company, :order, :author, :name, :body, :at)""",
                new MapSqlParameterSource("company", companyId).addValue("order", orderId).addValue("author", author)
                        .addValue("name", authorName).addValue("body", body).addValue("at", utc(at)), keys, new String[] {"id"});
        return keys.getKey().longValue();
    }

    @Override
    public long countMessages(long orderId) {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM order_messages WHERE order_id = :order",
                new MapSqlParameterSource("order", orderId), Long.class);
        return n == null ? 0 : n;
    }

    @Override
    public List<MessageRow> messages(Collection<Long> orderIds) {
        if (orderIds.isEmpty()) {
            return List.of();
        }
        return jdbc.query("""
                SELECT id, order_id, author, author_name, body, created_at FROM order_messages
                 WHERE order_id IN (:orders) ORDER BY order_id, id""",
                new MapSqlParameterSource("orders", orderIds),
                (rs, i) -> new MessageRow(rs.getLong("id"), rs.getLong("order_id"), rs.getString("author"), rs.getString("author_name"),
                        rs.getString("body"), instant(rs, "created_at")));
    }

    @Override
    public ThreadPage threads(long companyId, boolean awaiting, int offset, int limit) {
        MapSqlParameterSource p = new MapSqlParameterSource("company", companyId).addValue("offset", offset).addValue("limit", limit);
        String where = awaiting ? " WHERE m.author = 'BUYER'" : "";
        List<ThreadRow> rows = jdbc.query(SELECT_THREAD + THREADS + where + " ORDER BY m.created_at DESC, m.id DESC LIMIT :limit OFFSET :offset",
                p, (rs, i) -> thread(rs));
        Long total = jdbc.queryForObject("SELECT COUNT(*) " + THREADS + where, p, Long.class);
        return new ThreadPage(rows, total == null ? 0 : total);
    }

    @Override
    public Optional<ThreadRow> thread(long companyId, long orderId) {
        return jdbc.query(SELECT_THREAD + THREADS + " WHERE o.id_order = :order",
                new MapSqlParameterSource("company", companyId).addValue("order", orderId), (rs, i) -> thread(rs)).stream().findFirst();
    }

    private static SubOrderRef subOrder(ResultSet rs) throws SQLException {
        return new SubOrderRef(rs.getLong("id_order"), rs.getString("order_number"), rs.getString("state"),
                "EXTERNAL".equals(rs.getString("kind")));
    }

    private static ThreadRow thread(ResultSet rs) throws SQLException {
        return new ThreadRow(rs.getLong("id_order"), rs.getString("order_number"), rs.getString("purchase_number"),
                rs.getString("seller_name"), rs.getString("customer_name"), rs.getString("author"), rs.getString("body"),
                instant(rs, "created_at"), rs.getLong("n"));
    }

    private static Instant instant(ResultSet rs, String column) throws SQLException {
        LocalDateTime value = rs.getObject(column, LocalDateTime.class);
        return value == null ? null : value.toInstant(ZoneOffset.UTC);
    }

    private static LocalDateTime utc(Instant at) {
        return LocalDateTime.ofInstant(at, ZoneOffset.UTC);
    }
}
