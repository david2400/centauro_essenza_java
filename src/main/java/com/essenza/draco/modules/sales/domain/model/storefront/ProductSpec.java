package com.essenza.draco.modules.sales.domain.model.storefront;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Característica pública de un producto (ficha y comparador): nombre, valor y unidad. El valor se redondea a los decimales
 * de la unidad; sin unidad se quitan los ceros de sobra ({@code 2.50 → 2.5}, {@code 3.0 → 3}).
 */
public record ProductSpec(String name, BigDecimal value, String unit) {

    static final int MAX_DECIMALS = 6;

    public static ProductSpec of(String name, double value, String unit, Integer decimals) {
        BigDecimal number = BigDecimal.valueOf(value);
        number = decimals != null
                ? number.setScale(Math.max(0, Math.min(decimals, MAX_DECIMALS)), RoundingMode.HALF_UP)
                : number.stripTrailingZeros();
        if (number.scale() < 0) {
            number = number.setScale(0);
        }
        return new ProductSpec(name.strip(), number, unit == null || unit.isBlank() ? null : unit.strip());
    }
}
