package com.essenza.draco.modules.sales.application.services.order;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.order.OrderReservationDto;
import com.essenza.draco.modules.sales.application.input.order.FindOrderReservationsUseCase;
import com.essenza.draco.modules.sales.application.output.repository.OrderRepository;
import com.essenza.draco.shared.common.inventory.StockReservations;
import com.essenza.draco.shared.exceptions.NotFoundException;

/** Reservas de stock vigentes de una orden. */
@Service
public class FindOrderReservationsService implements FindOrderReservationsUseCase {

    private final OrderRepository orderRepository;
    private final StockReservations reservations;

    public FindOrderReservationsService(OrderRepository orderRepository, StockReservations reservations) {
        this.orderRepository = orderRepository;
        this.reservations = reservations;
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderReservationDto> reservations(Long orderId) {
        if (orderRepository.findById(orderId).isEmpty()) {
            throw new NotFoundException("No se encontró la orden " + orderId + ".");
        }
        return reservations.reservations(orderId).stream()
                .map(line -> new OrderReservationDto(line.id(), line.lineId(), line.skuId(), line.warehouseId(),
                        line.quantity(), line.status(), line.expiresAt()))
                .toList();
    }
}
