package com.essenza.draco.modules.analytics.application.services.sales_analytics;

import com.essenza.draco.modules.analytics.application.input.sales_analytics.GenerateSalesReportUseCase;
import com.essenza.draco.modules.analytics.application.input.sales_analytics.GenerateSalesTrendsUseCase;
import com.essenza.draco.modules.analytics.application.dto.sales_analytics.SalesAnalyticsDto;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class GenerateSalesTrendsService implements GenerateSalesTrendsUseCase {

    private final GenerateSalesReportUseCase generateSalesReport;

    public GenerateSalesTrendsService(GenerateSalesReportUseCase generateSalesReport) {
        this.generateSalesReport = generateSalesReport;
    }

    @Override
    public List<SalesAnalyticsDto> generateSalesTrends(LocalDate startDate, LocalDate endDate, String period) {
        List<SalesAnalyticsDto> trends = new ArrayList<>();
        LocalDate currentDate = startDate;

        while (!currentDate.isAfter(endDate)) {
            LocalDate periodEnd = calculatePeriodEnd(currentDate, period);
            if (periodEnd.isAfter(endDate)) {
                periodEnd = endDate;
            }

            trends.add(generateSalesReport.generateSalesReport(currentDate, periodEnd, period));
            currentDate = periodEnd.plusDays(1);
        }

        return trends;
    }

    private LocalDate calculatePeriodEnd(LocalDate start, String period) {
        switch (period == null ? "" : period.toUpperCase()) {
            case "DAILY":
                return start;
            case "WEEKLY":
                return start.plusDays(6);
            case "MONTHLY":
                return start.plusMonths(1).minusDays(1);
            case "YEARLY":
                return start.plusYears(1).minusDays(1);
            default:
                return start;
        }
    }
}
