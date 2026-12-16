package com.essenza.draco.modules.sales.infrastructure.outbound.repositories.storefront;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.time.Clock;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;

import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore.SearchFilter;

class StorefrontSearchIndexJdbcTest {

    private static SearchFilter text(String q) {
        return new SearchFilter("%" + q + "%", null, null, null, null, null, false, null, null, q);
    }

    @Test
    void conFullTextElTextoUsaMatchEnModoBooleano() {
        MapSqlParameterSource p = new MapSqlParameterSource();
        String where = StorefrontSearchIndexJdbc.where(text("camisa lino"), p, true).toString();

        assertThat(where).contains("MATCH(s.search_text) AGAINST(:ft IN BOOLEAN MODE)").doesNotContain("LIKE");
        assertThat(p.getValue("ft")).isEqualTo("+\"camisa\" +\"lino\"");
    }

    @Test
    void sinFullTextOConPalabrasDeUnaLetraUsaLike() {
        MapSqlParameterSource p = new MapSqlParameterSource();
        assertThat(StorefrontSearchIndexJdbc.where(text("camisa"), p, false).toString())
                .contains("s.search_text LIKE :like").doesNotContain("MATCH");

        MapSqlParameterSource q = new MapSqlParameterSource();
        assertThat(StorefrontSearchIndexJdbc.where(text("a"), q, true).toString()).contains("LIKE :like");
        assertThat(q.hasValue("ft")).isFalse();
    }

    @Test
    void losFiltrosLeenLasColumnasYaCalculadas() {
        MapSqlParameterSource p = new MapSqlParameterSource();
        SearchFilter f = new SearchFilter(null, 3L, 7L, new BigDecimal("10"), new BigDecimal("90"), null, true, "USED", 4);
        String where = StorefrontSearchIndexJdbc.where(f, p, true).toString();

        assertThat(where).contains("s.category_id = :category", "s.brand_id IN (:brands)", "s.from_price >= :minPrice",
                "s.from_price <= :maxPrice", "s.deal = 1", "s.has_used = 1", "s.rating_avg >= :minRating");
        // Nada de subconsultas por fila: ese es el punto del índice.
        assertThat(where).doesNotContain("SELECT", "EXISTS");
    }

    @Test
    void variasMarcasSeFiltranConInYSinRepetir() {
        MapSqlParameterSource p = new MapSqlParameterSource();
        SearchFilter f = new SearchFilter(null, null, 7L, null, null, null, false, null, null, null, List.of(7L, 9L, 9L));

        assertThat(StorefrontSearchIndexJdbc.where(f, p, true).toString()).contains("s.brand_id IN (:brands)");
        assertThat(p.getValue("brands")).isEqualTo(List.of(7L, 9L));
        // Contar por marca no debe filtrar por marca (si no, solo se verían las ya elegidas).
        assertThat(f.without(StorefrontReadStore.Facet.BRAND).brands()).isEmpty();
        assertThat(f.without(StorefrontReadStore.Facet.PRICE).brands()).containsExactly(7L, 9L);
    }

    @Test
    void soloAceptaCondicionesConocidas() {
        assertThat(StorefrontSearchIndexJdbc.conditionColumn("REFURBISHED")).isEqualTo("s.has_refurbished");
        assertThatThrownBy(() -> StorefrontSearchIndexJdbc.conditionColumn("1=1; DROP")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void relevanciaSoloConTexto() {
        assertThat(StorefrontSearchIndexJdbc.orderBy("RELEVANCE", true)).contains("MATCH");
        assertThat(StorefrontSearchIndexJdbc.orderBy("RELEVANCE", false)).isEqualTo(" ORDER BY s.product_id DESC");
        assertThat(StorefrontSearchIndexJdbc.orderBy("PRICE_ASC", true)).isEqualTo(" ORDER BY s.from_price, s.product_id DESC");
        assertThat(StorefrontSearchIndexJdbc.orderBy(null, false)).isEqualTo(" ORDER BY s.product_id DESC");
    }

    @Test
    void sirveDesdeElIndiceSoloDespuesDeReconstruirYNuncaPorVendedor() {
        NamedParameterJdbcTemplate jdbc = mock(NamedParameterJdbcTemplate.class);
        Map<String, Object> range = new HashMap<>();
        range.put("lo", null);
        range.put("hi", null);
        when(jdbc.queryForMap(anyString(), any(SqlParameterSource.class))).thenReturn(range);
        when(jdbc.update(anyString(), any(SqlParameterSource.class))).thenReturn(0);
        when(jdbc.queryForObject(anyString(), any(SqlParameterSource.class), eq(Integer.class))).thenReturn(1);
        StorefrontSearchIndexJdbc index = new StorefrontSearchIndexJdbc(jdbc, true, Clock.systemUTC());
        SearchFilter all = new SearchFilter(null, null, null, null, null);
        SearchFilter bySeller = new SearchFilter(null, null, null, null, null, 9L);

        assertThat(index.serves(1L, "COP", all)).isFalse();
        index.rebuild(1L, "COP");
        assertThat(index.serves(1L, "COP", all)).isTrue();
        assertThat(index.serves(1L, "USD", all)).isFalse();
        assertThat(index.serves(1L, "COP", bySeller)).isFalse();
        SearchFilter byAttribute = new SearchFilter(null, 3L, null, null, null, null, false, null, null, null, null, Map.of(1L, List.of(4L)));
        assertThat(index.serves(1L, "COP", byAttribute)).isFalse();
        assertThat(index.serves(1L, "COP", byAttribute.withoutAttributes())).isTrue();
    }

    @Test
    void apagadoNoReconstruyeNiSirve() {
        StorefrontSearchIndexJdbc index = new StorefrontSearchIndexJdbc(mock(NamedParameterJdbcTemplate.class), false, Clock.systemUTC());
        assertThat(index.rebuild(1L, "COP")).isZero();
        assertThat(index.serves(1L, "COP", new SearchFilter(null, null, null, null, null))).isFalse();
    }

    @Test
    void laReconstruccionUsaLasMismasExpresionesDelCatalogoEnVivo() {
        assertThat(StorefrontSearchIndexJdbc.UPSERT).contains(StorefrontJdbcAdapter.VISIBLE_PRODUCT, StorefrontJdbcAdapter.FROM_PRICE,
                StorefrontJdbcAdapter.RATING).contains("ON DUPLICATE KEY UPDATE");
    }
}
