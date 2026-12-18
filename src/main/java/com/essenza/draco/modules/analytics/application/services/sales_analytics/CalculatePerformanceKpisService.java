package com.essenza.draco.modules.analytics.application.services.sales_analytics;

import com.essenza.draco.modules.analytics.application.input.sales_analytics.CalculatePerformanceKpisUseCase;
import com.essenza.draco.modules.analytics.application.input.sales_analytics.GenerateSalesReportUseCase;
import com.essenza.draco.modules.analytics.application.dto.sales_analytics.SalesAnalyticsDto;
import com.essenza.draco.modules.analytics.application.dto.sales_analytics.SalesPerformanceKpiDto;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class CalculatePerformanceKpisService implements CalculatePerformanceKpisUseCase {

    private final GenerateSalesReportUseCase generateSalesReport;

    public CalculatePerformanceKpisService(GenerateSalesReportUseCase generateSalesReport) {
        this.generateSalesReport = generateSalesReport;
    }

    @Override
    public SalesPerformanceKpiDto calculatePerformanceKpis(LocalDate startDate, LocalDate endDate) {
        SalesAnalyticsDto currentPeriod = generateSalesReport.generateSalesReport(startDate, endDate, "CUSTOM");
        SalesAnalyticsDto previousPeriod = generateSalesReport.generateSalesReport(
                startDate.minus(ChronoUnit.DAYS.between(startDate, endDate) + 1, ChronoUnit.DAYS),
                startDate.minusDays(1),
                "CUSTOM");

        return SalesPerformanceKpiDto.builder()
                .revenueGrowth(SalesAnalyticsSupport.growthRate(previousPeriod.getTotalRevenue(), currentPeriod.getTotalRevenue()))
                .orderGrowth(SalesAnalyticsSupport.growthRate(
                        BigDecimal.valueOf(previousPeriod.getTotalOrders()),
                        BigDecimal.valueOf(currentPeriod.getTotalOrders())))
                .customerGrowth(SalesAnalyticsSupport.growthRate(
                        BigDecimal.valueOf(previousPeriod.getTotalCustomers()),
                        BigDecimal.valueOf(currentPeriod.getTotalCustomers())))
                .averageOrderValueGrowth(SalesAnalyticsSupport.growthRate(
                        previousPeriod.getAverageOrderValue(),
                        currentPeriod.getAverageOrderValue()))
                .conversionRateImprovement(currentPeriod.getConversionRate()
                        .subtract(previousPeriod.getConversionRate()))
                .build();
    }
}
