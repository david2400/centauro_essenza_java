package com.essenza.draco.modules.sales.application.services.order;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.input.order.DeleteOrderUseCase;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger.OrderHeader;
import com.essenza.draco.modules.sales.application.output.repository.OrderRepository;
import com.essenza.draco.modules.sales.domain.model.OrderStatus;
import com.essenza.draco.shared.common.inventory.StockReservations;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;

/** Elimina la orden validando dependencias, subpedidos y reservas de stock. */
@Service
@Transactional
public class DeleteOrderService implements DeleteOrderUseCase {

    private final OrderCrudSupport support;
    private final OrderRepository orderRepository;
    private final StockReservations reservations;

    public DeleteOrderService(OrderCrudSupport support, OrderRepository orderRepository, StockReservations reservations) {
        this.support = support;
        this.orderRepository = orderRepository;
        this.reservations = reservations;
    }

    @Override
    public boolean deleteById(Long id) {
        if (orderRepository.findById(id).isEmpty()) {
            throw new NotFoundException("No se encontró la orden " + id + ".");
        }
        if (orderRepository.hasDependents(id)) {
            throw new ConflictException("No se puede eliminar la orden " + id
                    + ": tiene despachos o devoluciones asociados.");
        }
        OrderHeader header = support.header(id);
        if (support.ledger.marketplaceLink(id).isPresent()) {
            throw new ConflictException("La orden " + id + " es un subpedido de una compra multivendedor: cancélala en "
                    + "lugar de eliminarla.");
        }
        if (header.stockManaged()) {
            OrderStatus status = OrderStatus.tryParse(header.state()).orElse(OrderStatus.PENDING);
            if (status == OrderStatus.PENDING) {
                reservations.releaseOrder(id, false);
            } else if (status != OrderStatus.CANCELLED) {
                throw new ConflictException("Solo se pueden eliminar órdenes pendientes o canceladas: la orden " + id
                        + " está " + status + ". Cancélala primero.");
            }
        }
        return orderRepository.deleteById(id);
    }
}
