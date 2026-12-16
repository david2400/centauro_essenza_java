package com.essenza.draco.shared.common.promotions;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.essenza.draco.shared.common.promotions.PromotionPricing.Item;
import com.essenza.draco.shared.common.promotions.Promotions.PromotionRule;

/** Motor de promociones: packs primero, luego la mejor promoción por línea; nada se aplica dos veces. */
class PromotionPricingTest {

    static final LocalDateTime NOW = LocalDateTime.parse("2026-12-06T12:00:00");
    static final LocalDateTime START = NOW.minusDays(1);
    static final LocalDateTime END = NOW.plusDays(1);

    static PromotionRule timed(long id, String discountType, String value, Set<Long> products, boolean combinable) {
        return new PromotionRule(id, "Oferta " + id, Promotions.TIMED_PRICE, discountType, new BigDecimal(value), null, null, null, null,
                combinable, START, END, products, Set.of(), Map.of());
    }

    static PromotionRule buyPay(long id, int buy, int pay, Set<Long> categories) {
        return new PromotionRule(id, buy + "x" + pay, Promotions.BUY_X_PAY_Y, null, null, buy, pay, null, null, false, START, null,
                Set.of(), categories, Map.of());
    }

    static PromotionRule quantity(long id, int min, String percent, Set<Long> products) {
        return new PromotionRule(id, "Por cantidad", Promotions.QUANTITY_DISCOUNT, "PERCENT", new BigDecimal(percent), null, null, min,
                null, true, START, null, products, Set.of(), Map.of());
    }

    static PromotionRule pack(long id, String price, Map<Long, Integer> items) {
        return new PromotionRule(id, "Pack", Promotions.PACK, null, null, null, null, null, new BigDecimal(price), false, START, END,
                Set.of(), Set.of(), items);
    }

    static Item item(long sku, long product, Long category, String price, int quantity) {
        return new Item(sku, product, category, new BigDecimal(price), quantity);
    }

    @Test
    void ofertaConTiempoDescuentaPorUnidadYNoRigeFueraDeSusFechas() {
        var rules = List.of(timed(1, "PERCENT", "20", Set.of(3L), false));
        var result = PromotionPricing.apply(List.of(item(5, 3, null, "10000", 2)), rules, NOW, false);
        assertThat(result.discountOf(5)).isEqualByComparingTo("4000");
        assertThat(result.applied()).singleElement().satisfies(a -> assertThat(a.amount()).isEqualByComparingTo("4000"));

        assertThat(PromotionPricing.apply(List.of(item(5, 3, null, "10000", 2)), rules, END, false).total()).isZero();
        assertThat(PromotionPricing.promoPrice(rules.get(0), new BigDecimal("10000"))).isEqualByComparingTo("8000");
    }

    @Test
    void llevaTresPagaDosRegalaLaUnidadPorCadaGrupoCompleto() {
        var rules = List.of(buyPay(1, 3, 2, Set.of(9L)));
        assertThat(PromotionPricing.apply(List.of(item(5, 3, 9L, "30000", 7)), rules, NOW, false).discountOf(5))
                .isEqualByComparingTo("60000");
        assertThat(PromotionPricing.apply(List.of(item(5, 3, 9L, "30000", 2)), rules, NOW, false).total()).isZero();
    }

    @Test
    void descuentoPorCantidadSoloDesdeElMinimo() {
        var rules = List.of(quantity(1, 3, "10", Set.of(3L)));
        assertThat(PromotionPricing.apply(List.of(item(5, 3, null, "1000", 2)), rules, NOW, false).total()).isZero();
        assertThat(PromotionPricing.apply(List.of(item(5, 3, null, "1000", 3)), rules, NOW, false).total()).isEqualByComparingTo("300");
    }

    @Test
    void cadaLineaRecibeSoloLaPromocionQueMasAhorra() {
        var rules = List.of(timed(1, "PERCENT", "10", Set.of(3L), true), buyPay(2, 2, 1, Set.of(9L)));
        var result = PromotionPricing.apply(List.of(item(5, 3, 9L, "10000", 2)), rules, NOW, false);
        assertThat(result.discountOf(5)).isEqualByComparingTo("10000");
        assertThat(result.applied()).extracting(PromotionPricing.Applied::promotionId).containsExactly(2L);
        assertThat(result.combinable()).isFalse();

        var onlyCombinable = PromotionPricing.apply(List.of(item(5, 3, 9L, "10000", 2)), rules, NOW, true);
        assertThat(onlyCombinable.discountOf(5)).isEqualByComparingTo("2000");
        assertThat(onlyCombinable.combinable()).isTrue();
    }

    @Test
    void elPackUsaSusUnidadesYElRestoRecibeLaPromocionDeLinea() {
        // Pack: 1 perfume (3) + 1 crema (4) por 100.000; además 10 % en el perfume.
        var rules = List.of(pack(1, "100000", Map.of(3L, 1, 4L, 1)), timed(2, "PERCENT", "10", Set.of(3L), true));
        var items = List.of(item(5, 3, null, "90000", 2), item(6, 4, null, "30000", 1));
        var result = PromotionPricing.apply(items, rules, NOW, false);
        // Pack ahorra 20.000 (repartido 15.000 / 5.000); el segundo perfume, 10 % = 9.000.
        assertThat(result.discountOf(5)).isEqualByComparingTo("24000");
        assertThat(result.discountOf(6)).isEqualByComparingTo("5000");
        assertThat(result.total()).isEqualByComparingTo("29000");
        assertThat(result.applied()).extracting(PromotionPricing.Applied::promotionId).containsExactly(1L, 2L);
    }

    @Test
    void unPackQueNoAhorraOIncompletoNoSeAplica() {
        var expensive = List.of(pack(1, "200000", Map.of(3L, 1, 4L, 1)));
        var items = List.of(item(5, 3, null, "90000", 1), item(6, 4, null, "30000", 1));
        assertThat(PromotionPricing.apply(items, expensive, NOW, false).total()).isZero();

        var needsTwo = List.of(pack(1, "50000", Map.of(3L, 2)));
        assertThat(PromotionPricing.apply(List.of(item(5, 3, null, "90000", 1)), needsTwo, NOW, false).total()).isZero();
        assertThat(PromotionPricing.apply(List.of(item(5, 3, null, "90000", 5)), needsTwo, NOW, false).total())
                .isEqualByComparingTo("260000");
    }

    @Test
    void elDescuentoEnValorNoPasaDelPrecio() {
        var rules = List.of(timed(1, "AMOUNT", "5000", Set.of(3L), true));
        assertThat(PromotionPricing.apply(List.of(item(5, 3, null, "3000", 2)), rules, NOW, false).total())
                .isEqualByComparingTo("6000");
    }
}
