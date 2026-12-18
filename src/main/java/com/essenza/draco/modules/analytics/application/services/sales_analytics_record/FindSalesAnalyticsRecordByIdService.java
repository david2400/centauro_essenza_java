package com.essenza.draco.modules.analytics.application.services.sales_analytics_record;

import com.essenza.draco.modules.analytics.application.input.sales_analytics_record.FindSalesAnalyticsRecordByIdUseCase;
import com.essenza.draco.modules.analytics.application.output.repository.SalesAnalyticsRecordRepository;
import com.essenza.draco.modules.analytics.application.dto.sales_analytics.SalesAnalyticsRecordDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class FindSalesAnalyticsRecordByIdService implements FindSalesAnalyticsRecordByIdUseCase {

    private final SalesAnalyticsRecordRepository repository;

    public FindSalesAnalyticsRecordByIdService(SalesAnalyticsRecordRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<SalesAnalyticsRecordDto> findById(Long id) {
        return repository.findById(id);
    }
}
