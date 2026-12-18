package com.essenza.draco.modules.analytics.application.services.sales_analytics_record;

import com.essenza.draco.modules.analytics.application.input.sales_analytics_record.UpdateSalesAnalyticsRecordUseCase;
import com.essenza.draco.modules.analytics.application.output.repository.SalesAnalyticsRecordRepository;
import com.essenza.draco.modules.analytics.application.dto.sales_analytics.SalesAnalyticsRecordDto;
import com.essenza.draco.modules.analytics.application.dto.sales_analytics.UpdateSalesAnalyticsRecordDto;
import com.essenza.draco.shared.exceptions.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UpdateSalesAnalyticsRecordService implements UpdateSalesAnalyticsRecordUseCase {

    private final SalesAnalyticsRecordRepository repository;

    public UpdateSalesAnalyticsRecordService(SalesAnalyticsRecordRepository repository) {
        this.repository = repository;
    }

    @Override
    public SalesAnalyticsRecordDto update(Long id, UpdateSalesAnalyticsRecordDto input) {
        repository.findById(id).orElseThrow(() -> new NotFoundException("Sales analytics record not found: " + id));
        return repository.update(id, input);
    }
}
