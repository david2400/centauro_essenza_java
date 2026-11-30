package com.essenza.draco.modules.sales.domain.storefront;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.essenza.draco.modules.sales.domain.model.storefront.ProductSpec;

class ProductSpecTest {

    @Test
    void roundsToTheUnitDecimals() {
        assertThat(ProductSpec.of(" Peso ", 1.2345, " kg ", 2)).isEqualTo(new ProductSpec("Peso", new BigDecimal("1.23"), "kg"));
        assertThat(ProductSpec.of("Alto", 30, "cm", 0).value()).isEqualByComparingTo("30");
    }

    @Test
    void withoutUnitDropsExtraZeros() {
        assertThat(ProductSpec.of("Capas", 3.0, null, null)).isEqualTo(new ProductSpec("Capas", new BigDecimal("3"), null));
        assertThat(ProductSpec.of("Índice", 2.50, " ", null).value()).isEqualTo(new BigDecimal("2.5"));
        assertThat(ProductSpec.of("Lotes", 1200, null, null).value().toPlainString()).isEqualTo("1200");
    }
}
