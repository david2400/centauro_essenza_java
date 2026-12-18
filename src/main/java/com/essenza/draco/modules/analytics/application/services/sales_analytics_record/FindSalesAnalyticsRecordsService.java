package com.essenza.draco.modules.analytics.application.services.sales_analytics_record;

import com.essenza.draco.modules.analytics.application.input.sales_analytics_record.FindSalesAnalyticsRecordsUseCase;
import com.essenza.draco.modules.analytics.application.output.repository.SalesAnalyticsRecordRepository;
import com.essenza.draco.modules.analytics.application.dto.sales_analytics.SalesAnalyticsRecordDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class FindSalesAnalyticsRecordsService implements FindSalesAnalyticsRecordsUseCase {

    private final SalesAnalyticsRecordRepository repository;

    public FindSalesAnalyticsRecordsService(SalesAnalyticsRecordRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<SalesAnalyticsRecordDto> findAll() {
        return repository.findAll();
    }
}
