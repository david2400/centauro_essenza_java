package com.essenza.draco.modules.sales.domain.storefront;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.essenza.draco.modules.sales.domain.model.storefront.SearchText;

class SearchTextTest {

    @Test
    void cadaPalabraEsUnaFraseObligatoria() {
        assertThat(SearchText.booleanQuery("Camisa  Lino")).isEqualTo("+\"camisa\" +\"lino\"");
    }

    @Test
    void losOperadoresDelModoBooleanoNuncaLleganAMysql() {
        assertThat(SearchText.booleanQuery("+cami* -\"x\" (polo) <a> ~b @c")).isEqualTo("+\"cami\" +\"polo\"");
        assertThat(SearchText.booleanQuery("ref AB-123")).isEqualTo("+\"ref\" +\"ab\" +\"123\"");
    }

    @Test
    void conservaTildesYEnes() {
        assertThat(SearchText.terms("Niño Café")).containsExactly("niño", "café");
    }

    @Test
    void sinPalabrasUtilesNoHayConsulta() {
        assertThat(SearchText.booleanQuery(null)).isNull();
        assertThat(SearchText.booleanQuery("  ")).isNull();
        assertThat(SearchText.booleanQuery("a - * x")).isNull();
    }

    @Test
    void foldIgnoraTildesYMayusculas() {
        assertThat(SearchText.fold(" Café Niño ")).isEqualTo("cafe nino");
        assertThat(SearchText.fold(null)).isEmpty();
    }

    @Test
    void quitaRepetidasYLimitaLaCantidad() {
        assertThat(SearchText.terms("polo polo POLO")).containsExactly("polo");
        assertThat(SearchText.terms("aa bb cc dd ee ff gg hh ii jj")).hasSize(8);
    }
}
