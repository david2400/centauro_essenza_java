package com.essenza.draco.modules.shipping_logistics.tariff.application.services.tariff;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.tariff.application.dto.TariffDtos.QuoteDto;
import com.essenza.draco.modules.shipping_logistics.tariff.application.dto.TariffDtos.QuoteRequestDto;
import com.essenza.draco.modules.shipping_logistics.tariff.application.input.SimulateShippingQuoteUseCase;
import com.essenza.draco.modules.shipping_logistics.tariff.domain.TariffRuleViolation;
import com.essenza.draco.shared.common.logistics.ShippingQuotes;
import com.essenza.draco.shared.security.RequestActor;

@Service
public class SimulateShippingQuoteService implements SimulateShippingQuoteUseCase {

    private final TariffSupport support;

    public SimulateShippingQuoteService(TariffSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public QuoteDto simulate(QuoteRequestDto in) {
        RequestActor actor = support.actor();
        if (in == null) {
            throw new TariffRuleViolation("Faltan los datos de la cotización.");
        }
        List<ShippingQuotes.Item> items = in.items() == null ? List.of() : in.items().stream()
                .filter(i -> i != null && i.quantity() != null && i.quantity() > 0)
                .map(i -> new ShippingQuotes.Item(i.skuId(), i.productId(), i.quantity())).toList();
        ShippingQuotes.QuoteRequest request = new ShippingQuotes.QuoteRequest(in.originWarehouseId(), in.countryId(), in.stateId(),
                in.cityId(), in.destinationLabel(), items, in.declaredValue(), in.orderSubtotal(), in.shipDate(), in.carrierId());
        ShippingQuotes.QuoteResult result = in.pieces() != null && !in.pieces().isEmpty()
                ? support.quotes.quote(actor.companyId(), request, TariffSupport.pieces(in.pieces()))
                : support.quotes.quote(actor.companyId(), request);
        return TariffSupport.quoteDto(result);
    }
}
