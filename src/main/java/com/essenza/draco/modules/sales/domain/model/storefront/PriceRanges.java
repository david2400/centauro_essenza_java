package com.essenza.draco.modules.sales.domain.model.storefront;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Rangos de precio sugeridos para el filtro del catálogo: cortes "redondos" (1, 2, 2,5 o 5 × 10ⁿ) entre el menor y el
 * mayor precio de la búsqueda, para que se lean como "Hasta $50.000 · $50.000 a $100.000 · Más de $100.000".
 */
public final class PriceRanges {

    /** Cuántos rangos se buscan (pueden salir uno más o menos según dónde caigan los cortes redondos). */
    public static final int TARGET = 4;
    private static final double[] NICE = {1, 2, 2.5, 5, 10};

    private PriceRanges() {
    }

    /**
     * Cortes entre rangos, de menor a mayor, todos estrictamente entre {@code min} y {@code max}. Vacío si no hay
     * precios o si todos son iguales (un solo rango no ayuda a filtrar).
     */
    public static List<BigDecimal> cuts(BigDecimal min, BigDecimal max) {
        if (min == null || max == null || max.compareTo(min) <= 0) {
            return List.of();
        }
        BigDecimal step = niceStep(max.subtract(min).doubleValue() / TARGET);
        BigDecimal edge = min.divide(step, 0, RoundingMode.FLOOR).multiply(step).add(step);
        List<BigDecimal> cuts = new ArrayList<>();
        while (edge.compareTo(max) < 0 && cuts.size() < TARGET) {
            if (edge.compareTo(min) > 0) {
                cuts.add(plain(edge));
            }
            edge = edge.add(step);
        }
        return List.copyOf(cuts);
    }

    /** Sin ceros sobrantes y sin notación científica (25000, no 2.5E+4). */
    private static BigDecimal plain(BigDecimal value) {
        BigDecimal stripped = value.stripTrailingZeros();
        return stripped.scale() < 0 ? stripped.setScale(0) : stripped;
    }

    /** Menor número redondo (1, 2, 2,5, 5 × 10ⁿ) que no es menor que {@code raw}. */
    static BigDecimal niceStep(double raw) {
        double magnitude = Math.pow(10, Math.floor(Math.log10(raw)));
        for (double n : NICE) {
            if (n * magnitude >= raw) {
                return BigDecimal.valueOf(n * magnitude);
            }
        }
        return BigDecimal.valueOf(10 * magnitude);
    }
}
