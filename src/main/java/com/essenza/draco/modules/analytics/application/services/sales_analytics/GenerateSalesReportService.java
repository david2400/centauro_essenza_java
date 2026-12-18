package com.essenza.draco.modules.analytics.application.services.sales_analytics;

import com.essenza.draco.modules.analytics.application.input.sales_analytics.GenerateSalesReportUseCase;
import com.essenza.draco.modules.analytics.application.output.analytics.SalesDataAggregationPort;
import com.essenza.draco.modules.analytics.application.output.analytics.SalesKpiCalculationPort;
import com.essenza.draco.modules.analytics.application.dto.sales_analytics.SalesAnalyticsDto;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Service
public class GenerateSalesReportService implements GenerateSalesReportUseCase {

    private final SalesDataAggregationPort dataAggregationPort;
    private final SalesKpiCalculationPort kpiCalculationPort;

    public GenerateSalesReportService(SalesDataAggregationPort dataAggregationPort,
                                      SalesKpiCalculationPort kpiCalculationPort) {
        this.dataAggregationPort = dataAggregationPort;
        this.kpiCalculationPort = kpiCalculationPort;
    }

    @Override
    public SalesAnalyticsDto generateSalesReport(LocalDate startDate, LocalDate endDate, String period) {
        Map<String, Object> salesData = dataAggregationPort.aggregateSalesData(startDate, endDate);

        return SalesAnalyticsDto.builder()
                .date(endDate)
                .period(period)
                .totalRevenue(calculateTotalRevenue(salesData))
                .averageOrderValue(calculateAverageOrderValue(salesData))
                .totalOrders(getTotalOrders(salesData))
                .totalCustomers(getTotalCustomers(salesData))
                .newCustomers(getNewCustomers(startDate, endDate))
                .returningCustomers(getReturningCustomers(salesData))
                .conversionRate(calculateConversionRate(salesData))
                .customerAcquisitionCost(calculateCustomerAcquisitionCost(salesData))
                .customerLifetimeValue(calculateCustomerLifetimeValue(salesData))
                .revenueByCategory(getRevenueByCategory(salesData))
                .ordersByChannel(getOrdersByChannel(salesData))
                .revenueByRegion(getRevenueByRegion(salesData))
                .totalProductsSold(getTotalProductsSold(salesData))
                .refundAmount(getRefundAmount(salesData))
                .refundRate(calculateRefundRate(salesData))
                .build();
    }

    private BigDecimal calculateTotalRevenue(Map<String, Object> salesData) {
        return (BigDecimal) salesData.getOrDefault("total_revenue", BigDecimal.ZERO);
    }

    private BigDecimal calculateAverageOrderValue(Map<String, Object> salesData) {
        BigDecimal totalRevenue = calculateTotalRevenue(salesData);
        Integer totalOrders = getTotalOrders(salesData);
        if (totalOrders == 0) {
            return BigDecimal.ZERO;
        }
        return totalRevenue.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP);
    }

    private Integer getTotalOrders(Map<String, Object> salesData) {
        return (Integer) salesData.getOrDefault("total_orders", 0);
    }

    private Integer getTotalCustomers(Map<String, Object> salesData) {
        return (Integer) salesData.getOrDefault("total_customers", 0);
    }

    private Integer getNewCustomers(LocalDate startDate, LocalDate endDate) {
        return dataAggregationPort.countNewCustomers(startDate, endDate);
    }

    private Integer getReturningCustomers(Map<String, Object> salesData) {
        return (Integer) salesData.getOrDefault("returning_customers", 0);
    }

    private BigDecimal calculateConversionRate(Map<String, Object> salesData) {
        Integer visitors = (Integer) salesData.getOrDefault("visitors", 0);
        Integer purchases = getTotalOrders(salesData);
        return SalesAnalyticsSupport.conversionRate(visitors, purchases);
    }

    private BigDecimal calculateCustomerAcquisitionCost(Map<String, Object> salesData) {
        BigDecimal marketingSpend = (BigDecimal) salesData.getOrDefault("marketing_spend", BigDecimal.ZERO);
        Integer newCustomers = (Integer) salesData.getOrDefault("new_customers", 0);
        if (newCustomers == 0) {
            return BigDecimal.ZERO;
        }
        return marketingSpend.divide(BigDecimal.valueOf(newCustomers), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateCustomerLifetimeValue(Map<String, Object> salesData) {
        return kpiCalculationPort.calculateCustomerLifetimeValue(salesData);
    }

    private Map<String, BigDecimal> getRevenueByCategory(Map<String, Object> salesData) {
        return (Map<String, BigDecimal>) salesData.getOrDefault("revenue_by_category", new HashMap<>());
    }

    private Map<String, Integer> getOrdersByChannel(Map<String, Object> salesData) {
        return (Map<String, Integer>) salesData.getOrDefault("orders_by_channel", new HashMap<>());
    }

    private Map<String, BigDecimal> getRevenueByRegion(Map<String, Object> salesData) {
        return (Map<String, BigDecimal>) salesData.getOrDefault("revenue_by_region", new HashMap<>());
    }

    private Integer getTotalProductsSold(Map<String, Object> salesData) {
        return (Integer) salesData.getOrDefault("total_products_sold", 0);
    }

    private BigDecimal getRefundAmount(Map<String, Object> salesData) {
        return (BigDecimal) salesData.getOrDefault("refund_amount", BigDecimal.ZERO);
    }

    private BigDecimal calculateRefundRate(Map<String, Object> salesData) {
        BigDecimal totalRevenue = calculateTotalRevenue(salesData);
        BigDecimal refundAmount = getRefundAmount(salesData);
        if (totalRevenue.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return refundAmount.divide(totalRevenue, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
    }
}
