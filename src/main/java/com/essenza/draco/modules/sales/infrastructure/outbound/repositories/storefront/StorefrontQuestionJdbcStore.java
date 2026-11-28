package com.essenza.draco.modules.sales.infrastructure.outbound.repositories.storefront;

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

import com.essenza.draco.modules.sales.application.output.storefront.StorefrontQuestionStore;

/** {@code product_questions} con JDBC. Las fechas se guardan en UTC. */
@Repository
public class StorefrontQuestionJdbcStore implements StorefrontQuestionStore {

    private static final String SELECT = """
            SELECT q.id, q.product_id, p.name, p.slug, q.question, q.answer, q.status, q.created_at, q.answered_at
              FROM product_questions q JOIN products p ON p.id_product = q.product_id""";

    private final NamedParameterJdbcTemplate jdbc;

    public StorefrontQuestionJdbcStore(NamedParameterJdbcTemplate marketplaceJdbc) {
        this.jdbc = marketplaceJdbc;
    }

    @Override
    public long insert(long companyId, long productId, String question, Instant at) {
        GeneratedKeyHolder keys = new GeneratedKeyHolder();
        jdbc.update("""
                INSERT INTO product_questions (company_id, product_id, question, status, created_at)
                VALUES (:company, :product, :question, 'PENDING', :at)""",
                new MapSqlParameterSource("company", companyId).addValue("product", productId).addValue("question", question)
                        .addValue("at", utc(at)), keys, new String[] {"id"});
        return keys.getKey().longValue();
    }

    @Override
    public QuestionPage answered(long companyId, long productId, int offset, int limit) {
        MapSqlParameterSource p = new MapSqlParameterSource("company", companyId).addValue("product", productId)
                .addValue("offset", offset).addValue("limit", limit);
        String where = " WHERE q.company_id = :company AND q.product_id = :product AND q.status = 'ANSWERED'";
        List<QuestionRow> rows = jdbc.query(SELECT + where + " ORDER BY q.answered_at DESC, q.id DESC LIMIT :limit OFFSET :offset",
                p, (rs, i) -> row(rs));
        Long total = jdbc.queryForObject("SELECT COUNT(*) FROM product_questions q" + where, p, Long.class);
        return new QuestionPage(rows, total == null ? 0 : total);
    }

    @Override
    public QuestionPage byStatus(long companyId, String status, int offset, int limit) {
        MapSqlParameterSource p = new MapSqlParameterSource("company", companyId).addValue("status", status)
                .addValue("offset", offset).addValue("limit", limit);
        String where = " WHERE q.company_id = :company AND q.status = :status";
        List<QuestionRow> rows = jdbc.query(SELECT + where + " ORDER BY q.created_at, q.id LIMIT :limit OFFSET :offset",
                p, (rs, i) -> row(rs));
        Long total = jdbc.queryForObject("SELECT COUNT(*) FROM product_questions q" + where, p, Long.class);
        return new QuestionPage(rows, total == null ? 0 : total);
    }

    @Override
    public Optional<QuestionRow> find(long companyId, long id) {
        return jdbc.query(SELECT + " WHERE q.company_id = :company AND q.id = :id",
                new MapSqlParameterSource("company", companyId).addValue("id", id), (rs, i) -> row(rs)).stream().findFirst();
    }

    @Override
    public boolean resolve(long companyId, long id, String expectedStatus, String status, String answer, String by, Instant at) {
        return jdbc.update("""
                UPDATE product_questions SET status = :status, answer = :answer, answered_by = :by, answered_at = :at
                 WHERE company_id = :company AND id = :id AND status = :expected""",
                new MapSqlParameterSource("company", companyId).addValue("id", id).addValue("expected", expectedStatus)
                        .addValue("status", status).addValue("answer", answer).addValue("by", by).addValue("at", utc(at))) == 1;
    }

    private static QuestionRow row(ResultSet rs) throws SQLException {
        return new QuestionRow(rs.getLong(1), rs.getLong(2), rs.getString(3), rs.getString(4), rs.getString(5), rs.getString(6),
                rs.getString(7), instant(rs.getObject(8, LocalDateTime.class)), instant(rs.getObject(9, LocalDateTime.class)));
    }

    private static LocalDateTime utc(Instant at) {
        return at == null ? null : LocalDateTime.ofInstant(at, ZoneOffset.UTC);
    }

    private static Instant instant(LocalDateTime value) {
        return value == null ? null : value.toInstant(ZoneOffset.UTC);
    }
}
