package com.essenza.draco.modules.analytics.application.services.sales_analytics;

import com.essenza.draco.modules.analytics.application.input.sales_analytics.GenerateConversionFunnelUseCase;
import com.essenza.draco.modules.analytics.application.output.analytics.SalesDataAggregationPort;
import com.essenza.draco.modules.analytics.application.dto.sales_analytics.SalesConversionFunnelDto;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Map;

@Service
public class GenerateConversionFunnelService implements GenerateConversionFunnelUseCase {

    private final SalesDataAggregationPort dataAggregationPort;

    public GenerateConversionFunnelService(SalesDataAggregationPort dataAggregationPort) {
        this.dataAggregationPort = dataAggregationPort;
    }

    @Override
    public SalesConversionFunnelDto generateConversionFunnel(LocalDate startDate, LocalDate endDate) {
        Map<String, Integer> funnelSteps = dataAggregationPort.getFunnelData(startDate, endDate);

        int visitors = funnelSteps.getOrDefault("visitors", 0);
        int productViews = funnelSteps.getOrDefault("product_views", 0);
        int addToCart = funnelSteps.getOrDefault("add_to_cart", 0);
        int checkout = funnelSteps.getOrDefault("checkout", 0);
        int purchase = funnelSteps.getOrDefault("purchase", 0);

        return SalesConversionFunnelDto.builder()
                .visitors(visitors)
                .productViews(productViews)
                .addToCart(addToCart)
                .checkout(checkout)
                .purchase(purchase)
                .visitorToViewRate(SalesAnalyticsSupport.conversionRate(visitors, productViews))
                .viewToCartRate(SalesAnalyticsSupport.conversionRate(productViews, addToCart))
                .cartToCheckoutRate(SalesAnalyticsSupport.conversionRate(addToCart, checkout))
                .checkoutToPurchaseRate(SalesAnalyticsSupport.conversionRate(checkout, purchase))
                .overallConversionRate(SalesAnalyticsSupport.conversionRate(visitors, purchase))
                .build();
    }
}
