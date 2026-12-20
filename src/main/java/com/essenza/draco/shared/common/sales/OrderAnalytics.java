package com.essenza.draco.shared.common.sales;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** Datos de órdenes para analítica. Lo implementa ventas. */
public interface OrderAnalytics {

    /** Órdenes creadas entre {@code startDate} y {@code endDate} (inclusive). */
    List<OrderAnalyticsRow> findOrdersBetween(LocalDate startDate, LocalDate endDate);

    /** Suma de unidades vendidas en las órdenes dadas. */
    int sumProductQuantity(List<Long> orderIds);

    record OrderAnalyticsRow(Long id, Instant createdAt, BigDecimal total) {
    }
}
