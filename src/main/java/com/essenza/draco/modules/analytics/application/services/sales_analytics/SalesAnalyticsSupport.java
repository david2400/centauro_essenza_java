package com.essenza.draco.modules.analytics.application.services.sales_analytics;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Cálculos compartidos de las analíticas de ventas. */
final class SalesAnalyticsSupport {

    private SalesAnalyticsSupport() {
    }

    static BigDecimal conversionRate(int visitors, int conversions) {
        if (visitors == 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(conversions)
                .divide(BigDecimal.valueOf(visitors), 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
    }

    static BigDecimal growthRate(BigDecimal previous, BigDecimal current) {
        if (previous == null || previous.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return current.subtract(previous)
                .divide(previous, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
    }
}
