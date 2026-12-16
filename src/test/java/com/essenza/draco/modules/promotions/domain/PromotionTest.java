package com.essenza.draco.modules.promotions.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.essenza.draco.modules.promotions.domain.model.Promotion;

/** Validación de una promoción del panel: cada tipo con sus datos, y solo esos. */
class PromotionTest {

    static final LocalDateTime START = LocalDateTime.parse("2026-12-01T00:00:00");

    static Promotion of(String type, String discountType, String value, Integer buy, Integer pay, Integer min, String packPrice,
                        LocalDateTime end, List<Long> products, Map<Long, Integer> pack) {
        return new Promotion(null, " Navidad ", null, type, discountType, value == null ? null : new BigDecimal(value), buy, pay, min,
                packPrice == null ? null : new BigDecimal(packPrice), false, true, START, end, products, List.of(), pack);
    }

    @Test
    void unaOfertaConTiempoNecesitaFinYDejaSoloSusCampos() {
        assertThatThrownBy(() -> of("TIMED_PRICE", "PERCENT", "20", null, null, null, null, null, List.of(3L), null).validated())
                .hasMessageContaining("fecha de fin");
        Promotion ok = of("timed_price", "percent", "20", 3, 2, 5, "100", START.plusDays(5), List.of(3L, 3L, -1L), Map.of(4L, 1))
                .validated();
        assertThat(ok.type()).isEqualTo("TIMED_PRICE");
        assertThat(ok.name()).isEqualTo("Navidad");
        assertThat(ok.productIds()).containsExactly(3L);
        assertThat(ok.buyQuantity()).isNull();
        assertThat(ok.packItems()).isEmpty();
        assertThat(ok.status(START.plusDays(1))).isEqualTo("RUNNING");
        assertThat(ok.status(START.plusDays(5))).isEqualTo("ENDED");
        assertThat(ok.status(START.minusDays(1))).isEqualTo("SCHEDULED");
    }

    @Test
    void rechazaDatosQueNoTienenSentido() {
        assertThatThrownBy(() -> of("TIMED_PRICE", "PERCENT", "120", null, null, null, null, START.plusDays(1), List.of(3L), null)
                .validated()).hasMessageContaining("porcentaje");
        assertThatThrownBy(() -> of("BUY_X_PAY_Y", null, null, 2, 2, null, null, null, List.of(3L), null).validated())
                .hasMessageContaining("lleva X paga Y");
        assertThatThrownBy(() -> of("QUANTITY_DISCOUNT", "AMOUNT", "500", null, null, 1, null, null, List.of(3L), null).validated())
                .hasMessageContaining("desde 2 unidades");
        assertThatThrownBy(() -> of("BUY_X_PAY_Y", null, null, 3, 2, null, null, null, List.of(), null).validated())
                .hasMessageContaining("al menos un producto");
        assertThatThrownBy(() -> of("PACK", null, null, null, null, null, "50000", null, null, Map.of(3L, 1)).validated())
                .hasMessageContaining("dos unidades");
        assertThatThrownBy(() -> of("REGALO", null, null, null, null, null, null, null, List.of(3L), null).validated())
                .hasMessageContaining("Tipo");
    }

    @Test
    void unPackNoNecesitaCategoriasYGuardaSusUnidades() {
        Promotion pack = of("PACK", null, null, null, null, null, "150000", null, List.of(9L), Map.of(3L, 1, 4L, 2)).validated();
        assertThat(pack.packItems()).containsEntry(3L, 1).containsEntry(4L, 2);
        assertThat(pack.productIds()).isEmpty();
        assertThat(pack.packPrice()).isEqualByComparingTo("150000");
    }
}
