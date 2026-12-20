package com.essenza.draco.modules.sales.application.input.order;

import java.math.BigDecimal;
import java.util.List;

import com.essenza.draco.shared.common.logistics.ShippingQuotes;

/**
 * Opciones de envío para una orden del panel: el destino (ids del catálogo), las líneas (peso y medidas del catálogo),
 * la bodega que despacha y el subtotal. No guarda nada: al elegir una opción, la orden guarda transportadora, valor
 * y fecha prometida como hasta ahora, así un cambio posterior del tarifario no la altera.
 */
public interface OrderShippingQuoteUseCase {

    record Line(Long skuId, Long productId, Integer quantity) {
    }

    /**
     * {@code declaredValue} vacío = el subtotal (base del seguro). Sin líneas y con {@code orderId}, se usan las líneas
     * guardadas de esa orden.
     */
    record Request(Long orderId, Long warehouseId, Long countryId, Long stateId, Long cityId, String destinationLabel, List<Line> lines,
                   BigDecimal subtotal, BigDecimal declaredValue, Long carrierId) {
    }

    ShippingQuotes.QuoteResult quote(Request in);
}
