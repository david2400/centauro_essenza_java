package com.essenza.draco.modules.analytics.application.services.sales_analytics_record;

import com.essenza.draco.modules.analytics.application.input.sales_analytics_record.DeleteSalesAnalyticsRecordUseCase;
import com.essenza.draco.modules.analytics.application.output.repository.SalesAnalyticsRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DeleteSalesAnalyticsRecordService implements DeleteSalesAnalyticsRecordUseCase {

    private final SalesAnalyticsRecordRepository repository;

    public DeleteSalesAnalyticsRecordService(SalesAnalyticsRecordRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean deleteById(Long id) {
        return repository.deleteById(id);
    }
}
