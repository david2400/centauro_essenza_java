package com.essenza.draco.modules.analytics.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.essenza.draco.modules.analytics.application.input.sales_analytics.CalculatePerformanceKpisUseCase;
import com.essenza.draco.modules.analytics.application.input.sales_analytics.GenerateCohortAnalysisUseCase;
import com.essenza.draco.modules.analytics.application.input.sales_analytics.GenerateConversionFunnelUseCase;
import com.essenza.draco.modules.analytics.application.input.sales_analytics.GenerateSalesReportUseCase;
import com.essenza.draco.modules.analytics.application.input.sales_analytics.GenerateSalesTrendsUseCase;
import com.essenza.draco.modules.analytics.application.input.sales_analytics_record.CreateSalesAnalyticsRecordUseCase;
import com.essenza.draco.modules.analytics.application.input.sales_analytics_record.DeleteSalesAnalyticsRecordUseCase;
import com.essenza.draco.modules.analytics.application.input.sales_analytics_record.FindSalesAnalyticsRecordByIdUseCase;
import com.essenza.draco.modules.analytics.application.input.sales_analytics_record.FindSalesAnalyticsRecordsUseCase;
import com.essenza.draco.modules.analytics.application.input.sales_analytics_record.UpdateSalesAnalyticsRecordUseCase;
import com.essenza.draco.modules.analytics.application.output.analytics.SalesDataAggregationPort;
import com.essenza.draco.modules.analytics.application.output.analytics.SalesKpiCalculationPort;
import com.essenza.draco.modules.analytics.application.output.repository.SalesAnalyticsRecordRepository;
import com.essenza.draco.modules.analytics.application.services.sales_analytics.CalculatePerformanceKpisService;
import com.essenza.draco.modules.analytics.application.services.sales_analytics.GenerateCohortAnalysisService;
import com.essenza.draco.modules.analytics.application.services.sales_analytics.GenerateConversionFunnelService;
import com.essenza.draco.modules.analytics.application.services.sales_analytics.GenerateSalesReportService;
import com.essenza.draco.modules.analytics.application.services.sales_analytics.GenerateSalesTrendsService;
import com.essenza.draco.modules.analytics.application.services.sales_analytics_record.CreateSalesAnalyticsRecordService;
import com.essenza.draco.modules.analytics.application.services.sales_analytics_record.DeleteSalesAnalyticsRecordService;
import com.essenza.draco.modules.analytics.application.services.sales_analytics_record.FindSalesAnalyticsRecordByIdService;
import com.essenza.draco.modules.analytics.application.services.sales_analytics_record.FindSalesAnalyticsRecordsService;
import com.essenza.draco.modules.analytics.application.services.sales_analytics_record.UpdateSalesAnalyticsRecordService;
import com.essenza.draco.modules.analytics.infrastructure.inbound.rest.SalesAnalyticsController;
import com.essenza.draco.modules.analytics.infrastructure.inbound.rest.SalesAnalyticsRecordController;
import java.lang.reflect.Modifier;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

class SalesAnalyticsWiringTest {

    private AnnotationConfigApplicationContext context;

    @Configuration
    @EnableTransactionManagement(proxyTargetClass = true)
    static class Config {
    }

    @BeforeEach
    void setUp() {
        context = new AnnotationConfigApplicationContext();
        context.registerBean(SalesDataAggregationPort.class, () -> mock(SalesDataAggregationPort.class));
        context.registerBean(SalesKpiCalculationPort.class, () -> mock(SalesKpiCalculationPort.class));
        context.registerBean(SalesAnalyticsRecordRepository.class, () -> mock(SalesAnalyticsRecordRepository.class));
        context.register(Config.class, GenerateSalesReportService.class, GenerateSalesTrendsService.class,
                CalculatePerformanceKpisService.class, GenerateCohortAnalysisService.class,
                GenerateConversionFunnelService.class, CreateSalesAnalyticsRecordService.class,
                UpdateSalesAnalyticsRecordService.class, DeleteSalesAnalyticsRecordService.class,
                FindSalesAnalyticsRecordByIdService.class, FindSalesAnalyticsRecordsService.class,
                SalesAnalyticsController.class, SalesAnalyticsRecordController.class);
        context.refresh();
    }

    @AfterEach
    void close() {
        context.close();
    }

    @Test
    void cadaPuertoTieneUnaSolaImplementacion() {
        for (Class<?> port : List.of(GenerateSalesReportUseCase.class, GenerateSalesTrendsUseCase.class,
                CalculatePerformanceKpisUseCase.class, GenerateCohortAnalysisUseCase.class,
                GenerateConversionFunnelUseCase.class, CreateSalesAnalyticsRecordUseCase.class,
                UpdateSalesAnalyticsRecordUseCase.class, DeleteSalesAnalyticsRecordUseCase.class,
                FindSalesAnalyticsRecordByIdUseCase.class, FindSalesAnalyticsRecordsUseCase.class)) {
            assertThat(context.getBeansOfType(port)).as(port.getSimpleName()).hasSize(1);
        }
    }

    @Test
    void losControladoresSoloDependenDeInterfacesDeEntrada() {
        for (Class<?> controller : List.of(SalesAnalyticsController.class, SalesAnalyticsRecordController.class)) {
            for (var field : controller.getDeclaredFields()) {
                assertThat(field.getType().isInterface()).as(controller.getSimpleName() + "." + field.getName()).isTrue();
                assertThat(field.getType().getPackageName()).contains(".application.input");
            }
            assertThat(context.getBean(controller)).isNotNull();
        }
    }

    @Test
    void lasConsultasDeRegistrosSonDeSoloLecturaYLasEscriturasTransaccionales() {
        var source = new org.springframework.transaction.annotation.AnnotationTransactionAttributeSource();
        for (Class<?> type : List.of(CreateSalesAnalyticsRecordService.class, UpdateSalesAnalyticsRecordService.class,
                DeleteSalesAnalyticsRecordService.class, FindSalesAnalyticsRecordByIdService.class,
                FindSalesAnalyticsRecordsService.class)) {
            for (var method : type.getDeclaredMethods()) {
                if (!Modifier.isPublic(method.getModifiers())) {
                    continue;
                }
                var attribute = source.getTransactionAttribute(method, type);
                assertThat(attribute).as(type.getSimpleName() + "." + method.getName()).isNotNull();
                boolean readOnly = type == FindSalesAnalyticsRecordByIdService.class
                        || type == FindSalesAnalyticsRecordsService.class;
                assertThat(attribute.isReadOnly()).as(type.getSimpleName()).isEqualTo(readOnly);
            }
        }
    }
}
