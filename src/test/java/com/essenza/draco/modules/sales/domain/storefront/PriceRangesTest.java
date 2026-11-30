package com.essenza.draco.modules.sales.domain.storefront;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.essenza.draco.modules.sales.domain.model.storefront.PriceRanges;

class PriceRangesTest {

    private static List<String> cuts(String min, String max) {
        return PriceRanges.cuts(new BigDecimal(min), new BigDecimal(max)).stream().map(BigDecimal::toPlainString).toList();
    }

    @Test
    void cortesRedondosEntreElMenorYElMayor() {
        assertThat(cuts("12000", "95000")).containsExactly("25000", "50000", "75000");
        assertThat(cuts("8000", "230000")).containsExactly("100000", "200000");
    }

    @Test
    void funcionaConCentavos() {
        assertThat(cuts("1.5", "9.99")).containsExactly("2.5", "5", "7.5");
    }

    @Test
    void sinNotacionCientifica() {
        assertThat(PriceRanges.cuts(new BigDecimal("12000"), new BigDecimal("95000")))
                .allSatisfy(c -> assertThat(c.toString()).doesNotContain("E"));
    }

    @Test
    void sinRangosSiNoHayPreciosOSonTodosIguales() {
        assertThat(PriceRanges.cuts(null, null)).isEmpty();
        assertThat(cuts("5000", "5000")).isEmpty();
    }

    @Test
    void cadaCorteQuedaDentroDelIntervaloYNuncaMasDeCuatro() {
        assertThat(PriceRanges.cuts(new BigDecimal("1"), new BigDecimal("1000000")))
                .hasSizeLessThanOrEqualTo(PriceRanges.TARGET)
                .allSatisfy(c -> assertThat(c).isGreaterThan(BigDecimal.ONE).isLessThan(new BigDecimal("1000000")));
    }
}
