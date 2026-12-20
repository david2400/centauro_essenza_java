package com.essenza.draco.modules.analytics.infrastructure.outbound.adapter;

import com.essenza.draco.modules.analytics.application.output.analytics.SalesDataAggregationPort;
import com.essenza.draco.shared.common.sales.OrderAnalytics;
import com.essenza.draco.shared.common.sales.OrderAnalytics.OrderAnalyticsRow;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class SalesDataAggregationAdapter implements SalesDataAggregationPort {

    private static final DateTimeFormatter COHORT_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM").withZone(ZoneOffset.UTC);

    private final OrderAnalytics orderAnalytics;

    public SalesDataAggregationAdapter(OrderAnalytics orderAnalytics) {
        this.orderAnalytics = orderAnalytics;
    }

    @Override
    public Map<String, Object> aggregateSalesData(LocalDate startDate, LocalDate endDate) {
        List<OrderAnalyticsRow> orders = findOrdersBetween(startDate, endDate);
        BigDecimal totalRevenue = orders.stream()
                .map(OrderAnalyticsRow::total)
                .map(total -> total == null ? BigDecimal.ZERO : total)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int totalOrders = orders.size();
        int totalCustomers = totalOrders; // Without explicit customer data, fall back to unique orders
        int newCustomers = totalOrders; // Treat each order in the period as a new customer for now
        int returningCustomers = Math.max(0, totalCustomers - newCustomers);

        int totalProductsSold = calculateTotalProductsSold(orders);

        Map<String, Object> result = new HashMap<>();
        result.put("total_revenue", totalRevenue);
        result.put("total_orders", totalOrders);
        result.put("total_customers", totalCustomers);
        result.put("new_customers", newCustomers);
        result.put("returning_customers", returningCustomers);
        result.put("marketing_spend", BigDecimal.ZERO);
        result.put("revenue_by_category", Collections.emptyMap());
        result.put("orders_by_channel", Collections.emptyMap());
        result.put("revenue_by_region", Collections.emptyMap());
        result.put("total_products_sold", totalProductsSold);
        result.put("refund_amount", BigDecimal.ZERO);
        result.put("visitors", totalOrders * 4); // Simple proxy to avoid zero conversion rates

        return result;
    }

    @Override
    public int countNewCustomers(LocalDate startDate, LocalDate endDate) {
        return findOrdersBetween(startDate, endDate).size();
    }

    @Override
    public Map<String, List<Long>> getCustomerCohorts(LocalDate startDate, LocalDate endDate) {
        List<OrderAnalyticsRow> orders = findOrdersBetween(startDate, endDate);
        return orders.stream()
                .filter(order -> order.createdAt() != null)
                .collect(Collectors.groupingBy(
                        order -> COHORT_FORMATTER.format(order.createdAt()),
                        Collectors.mapping(OrderAnalyticsRow::id, Collectors.toList())
                ));
    }

    @Override
    public int countActiveCustomers(List<Long> customers, LocalDate referenceDate) {
        return customers == null ? 0 : customers.size();
    }

    @Override
    public Map<String, Integer> getFunnelData(LocalDate startDate, LocalDate endDate) {
        int totalOrders = findOrdersBetween(startDate, endDate).size();
        Map<String, Integer> funnel = new HashMap<>();
        funnel.put("visitors", Math.max(totalOrders * 4, 1));
        funnel.put("product_views", Math.max(totalOrders * 3, 1));
        funnel.put("add_to_cart", Math.max(totalOrders * 2, 1));
        funnel.put("checkout", Math.max(totalOrders, 1));
        funnel.put("purchase", Math.max(totalOrders, 1));
        return funnel;
    }

    private List<OrderAnalyticsRow> findOrdersBetween(LocalDate startDate, LocalDate endDate) {
        return orderAnalytics.findOrdersBetween(startDate, endDate);
    }

    private int calculateTotalProductsSold(List<OrderAnalyticsRow> orders) {
        if (orders.isEmpty()) {
            return 0;
        }
        List<Long> orderIds = orders.stream()
                .map(OrderAnalyticsRow::id)
                .toList();
        return orderAnalytics.sumProductQuantity(orderIds);
    }
}
