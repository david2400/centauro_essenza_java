package com.essenza.draco.modules.sales.application.services.order;

import org.springframework.stereotype.Service;

import com.essenza.draco.modules.sales.application.dto.order.OrderDto;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger.OrderHeader;
import com.essenza.draco.shared.exceptions.NotFoundException;

/** Apoyo compartido del ciclo de vida de la orden: cabecera con bloqueo y vista enriquecida. */
@Service
public class OrderCrudSupport {

    public static final String EXPIRED_REASON = "Reserva vencida: la orden no se pagó a tiempo.";

    final OrderLedger ledger;
    final OrderSoporte soporte;

    public OrderCrudSupport(OrderLedger ledger, OrderSoporte soporte) {
        this.ledger = ledger;
        this.soporte = soporte;
    }

    public OrderHeader header(Long id) {
        return ledger.lockOrder(id).orElseThrow(() -> new NotFoundException("No se encontró la orden " + id + "."));
    }

    public OrderDto view(Long id) {
        return soporte.view(id);
    }
}
