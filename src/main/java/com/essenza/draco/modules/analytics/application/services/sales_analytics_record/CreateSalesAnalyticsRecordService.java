package com.essenza.draco.modules.analytics.application.services.sales_analytics_record;

import com.essenza.draco.modules.analytics.application.input.sales_analytics_record.CreateSalesAnalyticsRecordUseCase;
import com.essenza.draco.modules.analytics.application.output.repository.SalesAnalyticsRecordRepository;
import com.essenza.draco.modules.analytics.application.dto.sales_analytics.CreateSalesAnalyticsRecordDto;
import com.essenza.draco.modules.analytics.application.dto.sales_analytics.SalesAnalyticsRecordDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CreateSalesAnalyticsRecordService implements CreateSalesAnalyticsRecordUseCase {

    private final SalesAnalyticsRecordRepository repository;

    public CreateSalesAnalyticsRecordService(SalesAnalyticsRecordRepository repository) {
        this.repository = repository;
    }

    @Override
    public SalesAnalyticsRecordDto create(CreateSalesAnalyticsRecordDto input) {
        return repository.create(input);
    }
}
