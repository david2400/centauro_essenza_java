package com.essenza.draco.modules.analytics.application.services.sales_analytics;

import com.essenza.draco.modules.analytics.application.input.sales_analytics.GenerateCohortAnalysisUseCase;
import com.essenza.draco.modules.analytics.application.output.analytics.SalesDataAggregationPort;
import com.essenza.draco.modules.analytics.application.dto.sales_analytics.SalesCohortAnalysisDto;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GenerateCohortAnalysisService implements GenerateCohortAnalysisUseCase {

    private final SalesDataAggregationPort dataAggregationPort;

    public GenerateCohortAnalysisService(SalesDataAggregationPort dataAggregationPort) {
        this.dataAggregationPort = dataAggregationPort;
    }

    @Override
    public List<SalesCohortAnalysisDto> generateCohortAnalysis(LocalDate startDate, LocalDate endDate) {
        Map<String, List<Long>> customerCohorts = dataAggregationPort.getCustomerCohorts(startDate, endDate);
        List<SalesCohortAnalysisDto> result = new ArrayList<>();

        for (Map.Entry<String, List<Long>> cohort : customerCohorts.entrySet()) {
            String cohortMonth = cohort.getKey();
            List<Long> customers = cohort.getValue();
            Map<String, BigDecimal> retentionByMonth = new HashMap<>();

            for (int month = 0; month <= 12; month++) {
                LocalDate retentionDate = LocalDate.parse(cohortMonth + "-01").plusMonths(month);
                if (retentionDate.isAfter(endDate)) {
                    break;
                }

                int activeCustomers = dataAggregationPort.countActiveCustomers(customers, retentionDate);
                BigDecimal retentionRate = BigDecimal.valueOf(activeCustomers)
                        .divide(BigDecimal.valueOf(Math.max(1, customers.size())), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));
                retentionByMonth.put("month_" + month, retentionRate);
            }

            result.add(SalesCohortAnalysisDto.builder()
                    .cohortMonth(cohortMonth)
                    .retentionByMonth(retentionByMonth)
                    .build());
        }

        return result;
    }
}
